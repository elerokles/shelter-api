package com.dsu.shelterapi;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdoptionService {

    private final AdoptionRequestRepository requestRepository;
    private final DogRepository dogRepository;
    private final AppUserRepository userRepository;

    public AdoptionService(AdoptionRequestRepository requestRepository,
                           DogRepository dogRepository,
                           AppUserRepository userRepository) {
        this.requestRepository = requestRepository;
        this.dogRepository = dogRepository;
        this.userRepository = userRepository;
    }

    public List<AdoptionRequest> findByDog(Long dogId) {
        if (!dogRepository.existsById(dogId)) {
            throw new NotFoundException("dog " + dogId + " not found");
        }
        return requestRepository.findByDog(dogId);
    }

    public List<AdoptionRequest> findMine(String username) {
        return requestRepository.findMine(username);
    }

    public AdoptionRequest get(Long id, String username, boolean admin) {
        AdoptionRequest r = find(id);
        requireOwnerOrAdmin(r, username, admin);
        return r;
    }

    @Transactional
    public AdoptionRequest create(Long dogId, String username,
                                  LocalDate visitDate, String message) {
        checkVisitDate(visitDate);
        Dog dog = dogRepository.findById(dogId)
                .orElseThrow(() -> new NotFoundException("dog " + dogId + " not found"));
        if (requestRepository.existsByDogIdAndOwnerUsername(dogId, username)) {
            throw new ConflictException("you already have an adoption request for dog " + dogId);
        }
        AppUser owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("user " + username + " not found"));
        return requestRepository.save(new AdoptionRequest(dog, owner, visitDate, message));
    }

    @Transactional
    public AdoptionRequest update(Long id, String username, LocalDate visitDate, String message) {
        checkVisitDate(visitDate);
        AdoptionRequest r = find(id);
        requireOwner(r, username);
        Long dogId = r.getDog().getId();
        if (requestRepository.existsByDogIdAndOwnerUsernameAndIdNot(dogId, username, id)) {
            throw new ConflictException("you already have an adoption request for dog " + dogId);
        }
        r.update(visitDate, message);
        return r;
    }

    @Transactional
    public void delete(Long id, String username, boolean admin) {
        AdoptionRequest r = find(id);
        requireOwnerOrAdmin(r, username, admin);
        requestRepository.delete(r);
    }

    private static void checkVisitDate(LocalDate visitDate) {
        LocalDate today = LocalDate.now();
        if (visitDate.isBefore(today.plusDays(1)) || visitDate.isAfter(today.plusDays(14))) {
            throw new IllegalArgumentException("visitDate must be 1 to 14 days after today");
        }
    }

    private AdoptionRequest find(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("adoption request " + id + " not found"));
    }

    private static void requireOwner(AdoptionRequest r, String username) {
        if (!r.isOwnedBy(username)) {
            throw new ForbiddenException(
                    "adoption request " + r.getId() + " belongs to another user");
        }
    }

    private static void requireOwnerOrAdmin(AdoptionRequest r, String username, boolean admin) {
        if (!admin) {
            requireOwner(r, username);
        }
    }
}
