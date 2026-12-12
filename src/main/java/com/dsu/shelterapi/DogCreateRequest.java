package com.dsu.shelterapi;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record DogCreateRequest(
        @NotBlank(message = "name is required")
        @Size(max = 50, message = "name must be at most 50 characters")
        String name,

        @NotBlank(message = "breed is required")
        @Size(max = 50, message = "breed must be at most 50 characters")
        String breed,

        @NotNull(message = "ageYears is required")
        @Min(value = 0, message = "ageYears must be 0 or more")
        Integer ageYears,

        @NotNull(message = "arrivedOn is required")
        @PastOrPresent(message = "arrivedOn cannot be in the future")
        LocalDate arrivedOn) {
}
