package com.staybits.gigmapapi.concerts.infrastructure.persistence.jpa.repositories;

import com.staybits.gigmapapi.concerts.domain.model.aggregates.Concert;
import com.staybits.gigmapapi.concerts.domain.model.entities.Venue;
import com.staybits.gigmapapi.concerts.domain.model.valueobjects.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConcertRepository extends JpaRepository<Concert, Long> {
    List<Concert> findByGenre(Genre genre);

    List<Concert> findByUserId(Long userId);

    List<Concert> findByAttendeesContaining(Long userId);

    List<Concert> findByDatehourGreaterThanEqualAndDatehourLessThan(LocalDateTime start, LocalDateTime end);

    boolean existsByDatehourAndVenue(LocalDateTime datehour, Venue venue);

    boolean existsByDatehourAndVenueAndIdNot(LocalDateTime datehour, Venue venue, Long id);
}
