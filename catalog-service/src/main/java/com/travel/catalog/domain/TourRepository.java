package com.travel.catalog.domain;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TourRepository extends JpaRepository<Tour, Long> {

    // Every tour is shown together with its destination. The entity graph makes
    // Hibernate fetch both in a single joined query instead of one extra query per
    // tour (the N+1 problem).

    @Override
    @EntityGraph(attributePaths = "destination")
    List<Tour> findAll();

    @Override
    @EntityGraph(attributePaths = "destination")
    Optional<Tour> findById(Long id);

    @EntityGraph(attributePaths = "destination")
    List<Tour> findByDestinationCityIgnoreCase(String city);
}
