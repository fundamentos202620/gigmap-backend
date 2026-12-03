package com.staybits.gigmapapi.relatedevents.domain.model.aggregates;

import com.staybits.gigmapapi.relatedevents.domain.model.entities.Venue;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventStatus;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventType;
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
@Table(name = "related_events")
public class RelatedEvent extends AuditableAbstractAggregateRoot<RelatedEvent> {

    @NotNull
    @Column(name = "concert_id", nullable = false)
    private Long concertId;

    @NotNull
    @Size(max = 200)
    @Column(nullable = false)
    private String titulo;

    @NotNull
    @FutureOrPresent
    @Column(nullable = false)
    private LocalDateTime datehour;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType tipo;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @NotNull
    @Column(name = "organizador_id", nullable = false)
    private Long organizadorId;

    @ElementCollection
    @CollectionTable(name = "related_event_participants", joinColumns = @JoinColumn(name = "related_event_id"))
    @Column(name = "user_id", nullable = false)
    private Set<Long> participantes = new HashSet<>();

    public RelatedEvent() {
        super();
    }

    public RelatedEvent(Long concertId, String titulo, LocalDateTime datehour, String descripcion, 
                       EventType tipo, Venue venue, EventStatus status, Long organizadorId) {
        this.concertId = concertId;
        this.titulo = titulo;
        this.datehour = datehour;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.venue = venue;
        this.status = status;
        this.organizadorId = organizadorId;
        this.participantes = new HashSet<>();
    }
}
