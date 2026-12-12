package com.dsu.shelterapi;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdoptionRequestRepository extends JpaRepository<AdoptionRequest, Long> {

    @Query("""
            select r from AdoptionRequest r
            join fetch r.dog d
            join fetch r.owner
            where d.id = :dogId
            order by r.visitDate
            """)
    List<AdoptionRequest> findByDog(@Param("dogId") Long dogId);

    @Query("""
            select r from AdoptionRequest r
            join fetch r.dog
            join fetch r.owner o
            where o.username = :username
            order by r.visitDate
            """)
    List<AdoptionRequest> findMine(@Param("username") String username);

    boolean existsByDogId(Long dogId);

    boolean existsByDogIdAndOwnerUsername(Long dogId, String username);

    boolean existsByDogIdAndOwnerUsernameAndIdNot(Long dogId, String username, Long id);
}
