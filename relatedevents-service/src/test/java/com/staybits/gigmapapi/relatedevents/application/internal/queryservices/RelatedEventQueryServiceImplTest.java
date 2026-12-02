package com.staybits.gigmapapi.relatedevents.application.internal.queryservices;

import com.staybits.gigmapapi.relatedevents.domain.model.queries.GetAllRelatedEventsQuery;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.relatedevents.support.UserReferences;
import com.staybits.gigmapapi.relatedevents.domain.model.entities.Venue;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventStatus;
import com.staybits.gigmapapi.relatedevents.domain.model.aggregates.RelatedEvent;
import com.staybits.gigmapapi.relatedevents.domain.model.queries.GetRelatedEventByIdQuery;
import com.staybits.gigmapapi.relatedevents.domain.model.queries.GetRelatedEventsByConcertIdQuery;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventType;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.RelatedEventRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RelatedEventQueryServiceImplTest {

    @Mock
    RelatedEventRepository relatedEventRepository;

    @InjectMocks
    RelatedEventQueryServiceImpl relatedEventQueryServiceImpl;

    BigDecimal latitud = new BigDecimal(100);
    BigDecimal longitud = new BigDecimal(100);

    Venue venue = new Venue("Estadio Nacional",latitud,longitud, "Lima",5000);


    UserReference user = UserReferences.artist(1L);

    RelatedEvent relatedEvent = new RelatedEvent(
            1L,
            "Titulo evento",
            LocalDateTime.now(),
            "Descripcion evento",
            EventType.AFTERPARTY,
            venue,
            EventStatus.PUBLICADO,
            user.id()
    );

    @Test
    void Test_GetRelatedEventById() {

        GetRelatedEventByIdQuery query =
                new GetRelatedEventByIdQuery(1L);

        when(relatedEventRepository.findById(1L))
                .thenReturn(Optional.of(relatedEvent));

        Optional<RelatedEvent> result =
                relatedEventQueryServiceImpl.handle(query);

        assertTrue(result.isPresent());
        assertEquals("Titulo evento", result.get().getTitulo());
    }

    @Test
    void Test_GetRelatedEventsByConcertId() {

        GetRelatedEventsByConcertIdQuery query =
                new GetRelatedEventsByConcertIdQuery(1L);

        List<RelatedEvent> events = List.of(relatedEvent);

        when(relatedEventRepository.findByConcertId(1L))
                .thenReturn(events);

        List<RelatedEvent> result =
                relatedEventQueryServiceImpl.handle(query);

        assertEquals(1, result.size());
        assertEquals("Titulo evento", result.get(0).getTitulo());
    }

    @Test
    void Test_GetAllRelatedEvents() {
        when(relatedEventRepository.findAll()).thenReturn(List.of(relatedEvent));

        assertEquals(1, relatedEventQueryServiceImpl.handle(new GetAllRelatedEventsQuery()).size());
    }
}
