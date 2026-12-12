package com.dsu.shelterapi;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Dog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String breed;
    private int ageYears;
    private LocalDate arrivedOn;

    protected Dog() { }

    public Dog(String name, String breed, int ageYears, LocalDate arrivedOn) {
        this.name = name;
        this.breed = breed;
        this.ageYears = ageYears;
        this.arrivedOn = arrivedOn;
    }

    public void update(String name, String breed, int ageYears, LocalDate arrivedOn) {
        this.name = name;
        this.breed = breed;
        this.ageYears = ageYears;
        this.arrivedOn = arrivedOn;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getBreed() { return breed; }
    public int getAgeYears() { return ageYears; }
    public LocalDate getArrivedOn() { return arrivedOn; }
}
