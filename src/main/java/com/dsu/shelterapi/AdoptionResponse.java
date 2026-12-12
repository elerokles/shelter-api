package com.dsu.shelterapi;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AdoptionResponse(Long id, Long dogId, String dogName, String owner,
                               LocalDateTime createdAt, LocalDate visitDate, String message) {

    public static AdoptionResponse from(AdoptionRequest r) {
        return new AdoptionResponse(r.getId(), r.getDog().getId(), r.getDog().getName(),
                r.getOwner().getUsername(), r.getCreatedAt(), r.getVisitDate(), r.getMessage());
    }
}
