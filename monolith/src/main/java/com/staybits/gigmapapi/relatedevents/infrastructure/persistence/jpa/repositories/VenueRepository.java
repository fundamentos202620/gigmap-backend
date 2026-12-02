package com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories;

import com.staybits.gigmapapi.relatedevents.domain.model.entities.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
    Optional<Venue> findByName(String name);
}
