package com.staybits.gigmapapi.relatedevents.application.internal.commandservices;

import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.ConcertsContextFacade;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.VenueRepository;
import com.staybits.gigmapapi.relatedevents.domain.model.aggregates.RelatedEvent;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.AddParticipantCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.CreateRelatedEventCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.DeleteRelatedEventCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.RemoveParticipantCommand;
import com.staybits.gigmapapi.relatedevents.domain.model.commands.UpdateRelatedEventCommand;
import com.staybits.gigmapapi.relatedevents.domain.services.RelatedEventCommandService;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.RelatedEventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class RelatedEventCommandServiceImpl implements RelatedEventCommandService {

    private final RelatedEventRepository relatedEventRepository;
    private final ConcertsContextFacade concertsContextFacade;
    private final UsersContextFacade usersContextFacade;
    private final VenueRepository venueRepository;

    public RelatedEventCommandServiceImpl(RelatedEventRepository relatedEventRepository,
                                         ConcertsContextFacade concertsContextFacade,
                                         UsersContextFacade usersContextFacade,
                                         VenueRepository venueRepository) {
        this.relatedEventRepository = relatedEventRepository;
        this.concertsContextFacade = concertsContextFacade;
        this.usersContextFacade = usersContextFacade;
        this.venueRepository = venueRepository;
    }

    @Override
    public RelatedEvent handle(CreateRelatedEventCommand command) {
        if (!concertsContextFacade.existsById(command.concertId())) {
            throw new IllegalArgumentException("Concert with id %s not found".formatted(command.concertId()));
        }

        var organizador = usersContextFacade.findById(command.organizadorId())
                .orElseThrow(() -> new IllegalArgumentException("User with id %s not found".formatted(command.organizadorId())));

        // Find Venue by name or create new one
        var venue = venueRepository.findByName(command.venue().getName())
                .orElseGet(() -> venueRepository.save(command.venue()));

        var relatedEvent = new RelatedEvent(
                command.concertId(),
                command.titulo(),
                command.datehour(),
                command.descripcion(),
                command.tipo(),
                venue,
                command.status(),
                organizador.id()
        );

        return relatedEventRepository.save(relatedEvent);
    }

    @Override
    public RelatedEvent handle(UpdateRelatedEventCommand command) {
        var existingEvent = relatedEventRepository.findById(command.id());

        if (existingEvent.isEmpty()) {
            return null;
        }

        var relatedEvent = existingEvent.get();
        // An event that already started keeps its date when other fields change
        if (!command.datehour().equals(relatedEvent.getDatehour()) && command.datehour().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("datehour cannot be in the past");
        }

        // Find Venue by name or create new one
        var venue = venueRepository.findByName(command.venue().getName())
                .orElseGet(() -> venueRepository.save(command.venue()));

        relatedEvent.setTitulo(command.titulo());
        relatedEvent.setDatehour(command.datehour());
        relatedEvent.setDescripcion(command.descripcion());
        relatedEvent.setVenue(venue);
        relatedEvent.setStatus(command.status());

        return relatedEventRepository.save(relatedEvent);
    }

    @Override
    public boolean handle(DeleteRelatedEventCommand command) {
        var relatedEvent = relatedEventRepository.findById(command.id());

        if (relatedEvent.isEmpty()) {
            return false;
        }

        relatedEventRepository.delete(relatedEvent.get());
        return true;
    }

    @Override
    public RelatedEvent handle(AddParticipantCommand command) {
        var existingEvent = relatedEventRepository.findById(command.relatedEventId());

        if (existingEvent.isEmpty()) {
            return null;
        }

        var relatedEvent = existingEvent.get();
        var user = usersContextFacade.findById(command.userId())
                .orElseThrow(() -> new IllegalArgumentException("User with id %s not found".formatted(command.userId())));

        relatedEvent.getParticipantes().add(user.id());
        return relatedEventRepository.save(relatedEvent);
    }

    @Override
    public RelatedEvent handle(RemoveParticipantCommand command) {
        var existingEvent = relatedEventRepository.findById(command.relatedEventId());

        if (existingEvent.isEmpty()) {
            return null;
        }

        var relatedEvent = existingEvent.get();
        relatedEvent.getParticipantes().remove(command.userId());
        return relatedEventRepository.save(relatedEvent);
    }
}
