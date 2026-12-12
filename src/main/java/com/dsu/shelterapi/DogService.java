package com.dsu.shelterapi;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DogService {

    private final DogRepository dogRepository;
    private final AdoptionRequestRepository requestRepository;

    public DogService(DogRepository dogRepository, AdoptionRequestRepository requestRepository) {
        this.dogRepository = dogRepository;
        this.requestRepository = requestRepository;
    }

    public List<Dog> search(Integer maxAge) {
        if (maxAge == null) {
            return dogRepository.findAllByOrderById();
        }
        if (maxAge < 0) {
            throw new IllegalArgumentException("maxAge must be 0 or more");
        }
        return dogRepository.findByAgeYearsLessThanEqualOrderById(maxAge);
    }

    public Dog get(Long id) {
        return dogRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("dog " + id + " not found"));
    }

    @Transactional
    public Dog create(DogCreateRequest request) {
        return dogRepository.save(new Dog(request.name(), request.breed(),
                request.ageYears(), request.arrivedOn()));
    }

    @Transactional
    public Dog update(Long id, DogCreateRequest request) {
        Dog dog = get(id);
        dog.update(request.name(), request.breed(), request.ageYears(), request.arrivedOn());
        return dog;
    }

    @Transactional
    public void delete(Long id) {
        if (!dogRepository.existsById(id)) {
            throw new NotFoundException("dog " + id + " not found");
        }
        if (requestRepository.existsByDogId(id)) {
            throw new ConflictException("dog " + id + " has adoption requests");
        }
        dogRepository.deleteById(id);
    }
}
