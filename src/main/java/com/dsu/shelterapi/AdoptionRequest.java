package com.dsu.shelterapi;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class AdoptionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dog_id")
    private Dog dog;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    private LocalDateTime createdAt;
    private LocalDate visitDate;
    private String message;

    protected AdoptionRequest() { }

    public AdoptionRequest(Dog dog, AppUser owner, LocalDate visitDate, String message) {
        this.dog = dog;
        this.owner = owner;
        this.createdAt = LocalDateTime.now();
        this.visitDate = visitDate;
        this.message = message;
    }

    public boolean isOwnedBy(String username) {
        return owner.getUsername().equals(username);
    }

    public void update(LocalDate visitDate, String message) {
        this.visitDate = visitDate;
        this.message = message;
    }

    public Long getId() { return id; }
    public Dog getDog() { return dog; }
    public AppUser getOwner() { return owner; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDate getVisitDate() { return visitDate; }
    public String getMessage() { return message; }
}
