package com.dsu.shelterapi;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DogRepository extends JpaRepository<Dog, Long> {

    List<Dog> findByAgeYearsLessThanEqualOrderById(int maxAge);

    List<Dog> findAllByOrderById();
}
