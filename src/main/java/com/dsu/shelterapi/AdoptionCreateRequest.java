package com.dsu.shelterapi;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdoptionCreateRequest(
        @NotNull(message = "visitDate is required")
        LocalDate visitDate,

        @NotBlank(message = "message is required")
        @Size(min = 10, max = 500, message = "message must be 10 to 500 characters")
        String message) {
}
