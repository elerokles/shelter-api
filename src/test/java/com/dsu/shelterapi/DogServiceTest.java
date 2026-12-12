package com.dsu.shelterapi;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DogServiceTest {

    private DogRepository dogRepository;
    private AdoptionRequestRepository requestRepository;
    private DogService service;

    @BeforeEach
    void setUp() {
        dogRepository = mock(DogRepository.class);
        requestRepository = mock(AdoptionRequestRepository.class);
        service = new DogService(dogRepository, requestRepository);
    }

    @Test
    void deleteRefusesDogWithRequests() {
        when(dogRepository.existsById(1L)).thenReturn(true);
        when(requestRepository.existsByDogId(1L)).thenReturn(true);

        ConflictException e = assertThrows(ConflictException.class, () -> service.delete(1L));
        assertEquals("dog 1 has adoption requests", e.getMessage());
        verify(dogRepository, never()).deleteById(any());
    }

    @Test
    void deleteDogWithoutRequests() {
        when(dogRepository.existsById(4L)).thenReturn(true);
        when(requestRepository.existsByDogId(4L)).thenReturn(false);

        service.delete(4L);

        verify(dogRepository).deleteById(4L);
    }

    @Test
    void searchRefusesNegativeMaxAge() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.search(-1));
        assertEquals("maxAge must be 0 or more", e.getMessage());
    }
}
