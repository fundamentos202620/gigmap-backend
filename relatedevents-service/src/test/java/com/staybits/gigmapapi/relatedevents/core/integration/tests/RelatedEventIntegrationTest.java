package com.staybits.gigmapapi.relatedevents.core.integration.tests;

import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.ConcertsContextFacade;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.relatedevents.support.UserReferences;
import com.staybits.gigmapapi.relatedevents.domain.model.entities.Venue;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventStatus;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.VenueRepository;
import com.staybits.gigmapapi.relatedevents.interfaces.rest.resources.VenueResource;
import com.staybits.gigmapapi.relatedevents.domain.model.aggregates.RelatedEvent;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventType;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.RelatedEventRepository;
import com.staybits.gigmapapi.relatedevents.interfaces.rest.RelatedEventsController;
import com.staybits.gigmapapi.relatedevents.interfaces.rest.resources.CreateRelatedEventResource;
import com.staybits.gigmapapi.relatedevents.interfaces.rest.resources.RelatedEventResource;
import com.staybits.gigmapapi.relatedevents.interfaces.rest.resources.UpdateRelatedEventResource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
class RelatedEventIntegrationTest {

    @Autowired
    private RelatedEventsController relatedEventsController;

    @Autowired
    private RelatedEventRepository relatedEventRepository;

    @MockitoBean
    private ConcertsContextFacade concertsContextFacade;

    @MockitoBean
    private UsersContextFacade usersContextFacade;

    @Autowired
    private VenueRepository venueRepository;


    @Test
    void testCreateRelatedEvent() {
        // Arrange
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        UserReference artist = UserReferences.register(usersContextFacade, "ARTIST");
        Venue venue = venueRepository.save(
                new Venue("Venue " + uniqueSuffix, new BigDecimal("10.0"), new BigDecimal("20.0"), "Address", 5000));
        Long concertId = 1L;
        when(concertsContextFacade.existsById(concertId)).thenReturn(true);

        VenueResource venueResource = new VenueResource("Venue " + uniqueSuffix, "Address", new BigDecimal("10.0"),
                new BigDecimal("20.0"), 5000);
        CreateRelatedEventResource resource = new CreateRelatedEventResource(
                concertId,
                "Pre-Party " + uniqueSuffix,
                LocalDateTime.now().plusDays(10).minusHours(2),
                "Description",
                "PREVIA",
                venueResource,
                "PUBLICADO",
                artist.id());

        // Act
        ResponseEntity<RelatedEventResource> response = relatedEventsController.createRelatedEvent(resource);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Pre-Party " + uniqueSuffix, response.getBody().titulo());

        // Verify in DB
        Optional<RelatedEvent> event = relatedEventRepository.findById(response.getBody().id());
        assertTrue(event.isPresent());
        assertEquals("Pre-Party " + uniqueSuffix, event.get().getTitulo());
    }

    @Test
    void testGetRelatedEventById() {
        // Arrange
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        UserReference artist = UserReferences.register(usersContextFacade, "ARTIST");
        Venue venue = venueRepository.save(
                new Venue("Venue " + uniqueSuffix, new BigDecimal("10.0"), new BigDecimal("20.0"), "Address", 5000));
        Long concertId = 1L;
        when(concertsContextFacade.existsById(concertId)).thenReturn(true);
        RelatedEvent event = relatedEventRepository.save(new RelatedEvent(concertId, "Event", LocalDateTime.now().plusDays(5), "Desc",
                EventType.PREVIA, venue, EventStatus.PUBLICADO, artist.id()));

        // Act
        ResponseEntity<RelatedEventResource> response = relatedEventsController.getRelatedEventById(event.getId());

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(event.getId(), response.getBody().id());
    }

    @Test
    void testUpdateRelatedEvent() {
        // Arrange
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        UserReference artist = UserReferences.register(usersContextFacade, "ARTIST");
        Venue venue = venueRepository.save(
                new Venue("Venue " + uniqueSuffix, new BigDecimal("10.0"), new BigDecimal("20.0"), "Address", 5000));
        Long concertId = 1L;
        when(concertsContextFacade.existsById(concertId)).thenReturn(true);
        RelatedEvent event = relatedEventRepository.save(new RelatedEvent(concertId, "Old Title", LocalDateTime.now().plusDays(5),
                "Desc", EventType.PREVIA, venue, EventStatus.PUBLICADO, artist.id()));

        VenueResource venueResource = new VenueResource("New Venue", "New Address", new BigDecimal("11.0"),
                new BigDecimal("21.0"), 6000);
        UpdateRelatedEventResource updateResource = new UpdateRelatedEventResource(
                event.getId(),
                "New Title",
                LocalDateTime.now().plusHours(1),
                "New Desc",
                venueResource,
                "ENCURSO");

        // Act
        ResponseEntity<RelatedEventResource> response = relatedEventsController.updateRelatedEvent(event.getId(),
                updateResource);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("New Title", response.getBody().titulo());

        // Verify in DB
        Optional<RelatedEvent> updatedEvent = relatedEventRepository.findById(event.getId());
        assertTrue(updatedEvent.isPresent());
        assertEquals("New Title", updatedEvent.get().getTitulo());
    }
}
