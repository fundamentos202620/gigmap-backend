package com.staybits.gigmapapi.relatedevents.application.internal.commandservices;

import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.ConcertsContextFacade;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.relatedevents.support.UserReferences;
import com.staybits.gigmapapi.relatedevents.domain.model.entities.Venue;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventStatus;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.VenueRepository;
import com.staybits.gigmapapi.relatedevents.domain.model.aggregates.RelatedEvent;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.AddParticipantCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.CreateRelatedEventCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.DeleteRelatedEventCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.RemoveParticipantCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.UpdateRelatedEventCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventType;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.RelatedEventRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RelatedEventCommandServiceImplTest {

    @Mock
    RelatedEventRepository relatedEventRepository;

    @Mock
    ConcertsContextFacade concertsContextFacade;

    @Mock
    UsersContextFacade usersContextFacade;

    @Mock
    VenueRepository venueRepository;

    @InjectMocks
    RelatedEventCommandServiceImpl relatedEventCommandServiceImpl;

    BigDecimal latitud = new BigDecimal(100);
    BigDecimal longitud = new BigDecimal(100);

    Venue venue = new Venue("Estadio Nacional",latitud,longitud, "Lima",5000);

    UserReference user = UserReferences.artist(1L);

    CreateRelatedEventCommand createCommand =
            new CreateRelatedEventCommand(
                    1L,
                    "Titulo evento",
                    LocalDateTime.now(),
                    "Descripcion evento",
                    EventType.AFTERPARTY,
                    venue,
                    EventStatus.PUBLICADO,
                    1L
            );

    @Test
    void Test_CreateRelatedEvent() {

        when(concertsContextFacade.existsById(1L)).thenReturn(true);

        when(usersContextFacade.findById(1L))
                .thenReturn(Optional.of(user));

        when(venueRepository.findByName("Estadio Nacional"))
                .thenReturn(Optional.of(venue));

        when(relatedEventRepository.save(any(RelatedEvent.class)))
                .thenAnswer(i -> i.getArgument(0));

        var result = relatedEventCommandServiceImpl.handle(createCommand);

        assertNotNull(result);
        assertEquals("Titulo evento", result.getTitulo());
    }

    @Test
    void Test_UpdateRelatedEvent() {

        RelatedEvent relatedEvent = new RelatedEvent(
                1L,
                "Evento",
                LocalDateTime.now(),
                "Descripcion",
                EventType.AFTERPARTY,
                venue,
                EventStatus.PUBLICADO,
                user.id()
        );

        UpdateRelatedEventCommand updateCommand =
                new UpdateRelatedEventCommand(
                        1L,
                        "Nuevo titulo",
                        LocalDateTime.now().plusDays(1),
                        "Nueva descripcion",
                        venue,
                        EventStatus.PUBLICADO
                );

        when(relatedEventRepository.findById(1L))
                .thenReturn(Optional.of(relatedEvent));

        when(venueRepository.findByName("Estadio Nacional"))
                .thenReturn(Optional.of(venue));

        when(relatedEventRepository.save(any(RelatedEvent.class)))
                .thenAnswer(i -> i.getArgument(0));

        var result = relatedEventCommandServiceImpl.handle(updateCommand);

        assertNotNull(result);
        assertEquals("Nuevo titulo", result.getTitulo());
    }

    @Test
    void Test_DeleteRelatedEvent() {

        RelatedEvent relatedEvent = new RelatedEvent(
                1L,
                "Evento",
                LocalDateTime.now(),
                "Descripcion",
                EventType.AFTERPARTY,
                venue,
                EventStatus.PUBLICADO,
                user.id()
        );

        DeleteRelatedEventCommand deleteCommand =
                new DeleteRelatedEventCommand(1L);

        when(relatedEventRepository.findById(1L))
                .thenReturn(Optional.of(relatedEvent));

        boolean result = relatedEventCommandServiceImpl.handle(deleteCommand);

        assertTrue(result);
    }

    @Test
    void Test_AddParticipant() {

        RelatedEvent relatedEvent = new RelatedEvent(
                1L,
                "Evento",
                LocalDateTime.now(),
                "Descripcion",
                EventType.AFTERPARTY,
                venue,
                EventStatus.PUBLICADO,
                user.id()
        );

        UserReference participante = UserReferences.fan(1L);

        AddParticipantCommand command =
                new AddParticipantCommand(1L, 1L);

        when(relatedEventRepository.findById(1L))
                .thenReturn(Optional.of(relatedEvent));

        when(usersContextFacade.findById(1L))
                .thenReturn(Optional.of(participante));

        when(relatedEventRepository.save(any(RelatedEvent.class)))
                .thenAnswer(i -> i.getArgument(0));

        var result = relatedEventCommandServiceImpl.handle(command);

        assertTrue(result.getParticipantes().contains(participante.id()));
    }

    @Test
    void Test_RemoveParticipant() {

        RelatedEvent relatedEvent = new RelatedEvent(
                1L,
                "Evento",
                LocalDateTime.now(),
                "Descripcion",
                EventType.AFTERPARTY,
                venue,
                EventStatus.PUBLICADO,
                user.id()
        );

        UserReference participante = UserReferences.fan(1L);

        relatedEvent.getParticipantes().add(participante.id());

        RemoveParticipantCommand command =
                new RemoveParticipantCommand(1L, 1L);

        when(relatedEventRepository.findById(1L))
                .thenReturn(Optional.of(relatedEvent));

        when(relatedEventRepository.save(any(RelatedEvent.class)))
                .thenAnswer(i -> i.getArgument(0));

        var result = relatedEventCommandServiceImpl.handle(command);

        assertFalse(result.getParticipantes().contains(participante.id()));
    }

    @Test
    void Test_CreateRelatedEvent_WithUnknownConcert() {
        when(concertsContextFacade.existsById(1L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> relatedEventCommandServiceImpl.handle(createCommand));
    }

    @Test
    void Test_CreateRelatedEvent_WithUnknownOrganizer() {
        when(concertsContextFacade.existsById(1L)).thenReturn(true);
        when(usersContextFacade.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> relatedEventCommandServiceImpl.handle(createCommand));
    }

    @Test
    void Test_UpdateStartedEvent_KeepingItsDate() {
        var started = LocalDateTime.now().minusHours(1);
        when(relatedEventRepository.findById(1L)).thenReturn(Optional.of(eventAt(started)));
        when(venueRepository.findByName("Estadio Nacional")).thenReturn(Optional.of(venue));
        when(relatedEventRepository.save(any(RelatedEvent.class))).thenAnswer(i -> i.getArgument(0));

        var result = relatedEventCommandServiceImpl.handle(updateAt(started));

        assertEquals(EventStatus.ENCURSO, result.getStatus());
    }

    @Test
    void Test_UpdateRelatedEvent_WithNewPastDate() {
        when(relatedEventRepository.findById(1L)).thenReturn(Optional.of(eventAt(LocalDateTime.now().plusDays(1))));

        assertThrows(IllegalArgumentException.class,
                () -> relatedEventCommandServiceImpl.handle(updateAt(LocalDateTime.now().minusDays(1))));
    }

    @Test
    void Test_UnknownRelatedEvent() {
        when(relatedEventRepository.findById(1L)).thenReturn(Optional.empty());

        assertNull(relatedEventCommandServiceImpl.handle(updateAt(LocalDateTime.now().plusDays(1))));
        assertNull(relatedEventCommandServiceImpl.handle(new AddParticipantCommand(1L, 1L)));
        assertNull(relatedEventCommandServiceImpl.handle(new RemoveParticipantCommand(1L, 1L)));
        assertFalse(relatedEventCommandServiceImpl.handle(new DeleteRelatedEventCommand(1L)));
    }

    @Test
    void Test_AddParticipant_WithUnknownUser() {
        when(relatedEventRepository.findById(1L)).thenReturn(Optional.of(eventAt(LocalDateTime.now())));
        when(usersContextFacade.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> relatedEventCommandServiceImpl.handle(new AddParticipantCommand(1L, 1L)));
    }

    private RelatedEvent eventAt(LocalDateTime datehour) {
        return new RelatedEvent(1L, "Evento", datehour, "Descripcion", EventType.PREVIA, venue,
                EventStatus.PUBLICADO, user.id());
    }

    private UpdateRelatedEventCommand updateAt(LocalDateTime datehour) {
        return new UpdateRelatedEventCommand(1L, "Evento", datehour, "Descripcion", venue, EventStatus.ENCURSO);
    }
}
