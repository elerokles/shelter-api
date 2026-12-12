package com.dsu.shelterapi;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class AdoptionServiceTest {

    private AdoptionRequestRepository requestRepository;
    private DogRepository dogRepository;
    private AppUserRepository userRepository;
    private AdoptionService service;

    private final Dog max = withId(new Dog("Max", "Beagle", 3, LocalDate.of(2026, 9, 14)), 1L);
    private final AppUser anna = new AppUser("anna", "hash", "USER");
    private final LocalDate inThreeDays = LocalDate.now().plusDays(3);

    private static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    private AdoptionRequest annasRequestForMax() {
        return withId(new AdoptionRequest(max, anna, inThreeDays, "I have a garden."), 1L);
    }

    @BeforeEach
    void setUp() {
        requestRepository = mock(AdoptionRequestRepository.class);
        dogRepository = mock(DogRepository.class);
        userRepository = mock(AppUserRepository.class);
        service = new AdoptionService(requestRepository, dogRepository, userRepository);
    }

    @Test
    void createRefusesSecondRequestForSameDog() {
        when(dogRepository.findById(1L)).thenReturn(Optional.of(max));
        when(requestRepository.existsByDogIdAndOwnerUsername(1L, "anna")).thenReturn(true);

        ConflictException e = assertThrows(ConflictException.class,
                () -> service.create(1L, "anna", inThreeDays, "Max again, please."));
        assertEquals("you already have an adoption request for dog 1", e.getMessage());
        verify(requestRepository, never()).save(any());
    }

    @Test
    void createRefusesVisitDateTooFarAhead() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "anna", LocalDate.now().plusDays(15), "Hello Max!"));
        assertEquals("visitDate must be 1 to 14 days after today", e.getMessage());
        verify(requestRepository, never()).save(any());
    }

    @Test
    void createRefusesVisitToday() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "anna", LocalDate.now(), "Hello Max!"));
    }

    @Test
    void createRefusesMissingDog() {
        when(dogRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.create(99L, "anna", inThreeDays, "Hello there!"));
    }

    @Test
    void createSavesWithTheLoggedInOwner() {
        when(dogRepository.findById(1L)).thenReturn(Optional.of(max));
        when(requestRepository.existsByDogIdAndOwnerUsername(1L, "anna")).thenReturn(false);
        when(userRepository.findByUsername("anna")).thenReturn(Optional.of(anna));
        when(requestRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        AdoptionRequest saved = service.create(1L, "anna", inThreeDays, "I have a garden.");

        assertEquals("anna", saved.getOwner().getUsername());
        assertSame(max, saved.getDog());
        assertEquals(inThreeDays, saved.getVisitDate());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void updateRefusesAnotherUser() {
        AdoptionRequest annas = annasRequestForMax();
        when(requestRepository.findById(1L)).thenReturn(Optional.of(annas));

        ForbiddenException e = assertThrows(ForbiddenException.class,
                () -> service.update(1L, "ben", inThreeDays.plusDays(1), "Not my request."));
        assertEquals("adoption request 1 belongs to another user", e.getMessage());
        assertEquals("I have a garden.", annas.getMessage());
    }

    @Test
    void updateDoesNotCountTheRequestItself() {
        AdoptionRequest annas = annasRequestForMax();
        when(requestRepository.findById(1L)).thenReturn(Optional.of(annas));
        when(requestRepository.existsByDogIdAndOwnerUsernameAndIdNot(1L, "anna", 1L))
                .thenReturn(false);

        AdoptionRequest updated = service.update(1L, "anna", inThreeDays.plusDays(1),
                "I can come in the morning.");

        assertEquals(inThreeDays.plusDays(1), updated.getVisitDate());
        assertEquals("I can come in the morning.", updated.getMessage());
    }

    @Test
    void adminMayDeleteAnotherUsersRequest() {
        AdoptionRequest annas = annasRequestForMax();
        when(requestRepository.findById(1L)).thenReturn(Optional.of(annas));

        assertDoesNotThrow(() -> service.delete(1L, "admin", true));
        verify(requestRepository).delete(annas);
    }
}
