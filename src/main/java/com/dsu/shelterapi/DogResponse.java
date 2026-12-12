package com.dsu.shelterapi;

import java.time.LocalDate;

public record DogResponse(Long id, String name, String breed, int ageYears, LocalDate arrivedOn) {

    public static DogResponse from(Dog dog) {
        return new DogResponse(dog.getId(), dog.getName(), dog.getBreed(),
                dog.getAgeYears(), dog.getArrivedOn());
    }
}
