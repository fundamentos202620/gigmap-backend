package com.staybits.gigmapapi.concerts.domain.model.aggregates;

import com.staybits.gigmapapi.concerts.domain.model.entities.Platform;
import com.staybits.gigmapapi.concerts.domain.model.entities.Venue;
import com.staybits.gigmapapi.concerts.domain.model.valueobjects.ConcertStatus;
import com.staybits.gigmapapi.concerts.domain.model.valueobjects.Genre;
import com.staybits.gigmapapi.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "concerts")
public class Concert extends AuditableAbstractAggregateRoot<Concert> {

    @NotNull
    @Size(max = 200)
    @Column(nullable = false)
    private String title;

    @NotNull
    @FutureOrPresent
    @Column(nullable = false)
    private LocalDateTime datehour;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 500)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConcertStatus status;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Genre genre;

    @ManyToOne
    @JoinColumn(name = "platform_id")
    private Platform platform;

    @ElementCollection
    @CollectionTable(name = "concert_attendees", joinColumns = @JoinColumn(name = "concert_id"))
    @Column(name = "user_id", nullable = false)
    private Set<Long> attendees = new HashSet<>();

    public Concert() {
        super();
    }

    public Concert(String title, LocalDateTime datehour, String description, String imageUrl, Venue venue, ConcertStatus status, Long userId, Genre genre, Platform platform) {
        this.title = title;
        this.datehour = datehour;
        this.description = description;
        this.imageUrl = imageUrl;
        this.venue = venue;
        this.status = status;
        this.userId = userId;
        this.genre = genre;
        this.platform = platform;
        this.attendees = new HashSet<>();
    }

}
