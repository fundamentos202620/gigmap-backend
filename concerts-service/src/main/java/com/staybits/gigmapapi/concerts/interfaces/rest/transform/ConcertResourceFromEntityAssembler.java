package com.staybits.gigmapapi.concerts.interfaces.rest.transform;

import java.util.Map;
import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.concerts.domain.model.aggregates.Concert;
import com.staybits.gigmapapi.concerts.interfaces.rest.resources.ConcertResource;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ConcertResourceFromEntityAssembler {

    public static ConcertResource toResourceFromEntity(Concert entity, Map<Long, UserReference> artists) {
        if (entity == null) return null;
        
        return new ConcertResource(
            entity.getId(),
            entity.getTitle(),
            entity.getDatehour(),
            entity.getStatus() != null ? entity.getStatus().name() : null,
            entity.getDescription(),
            entity.getImageUrl(),
            entity.getGenre() != null ? entity.getGenre().name() : null,
            PlatformAssembler.toResourceFromEntity(entity.getPlatform()),
            VenueAssembler.toResourceFromEntity(entity.getVenue()),
            entity.getAttendees() == null ? List.of() : List.copyOf(entity.getAttendees()),
            artists.get(entity.getUserId())
        );
    }

    public static List<ConcertResource> toResourcesFromEntities(List<Concert> entities, Map<Long, UserReference> artists) {
        if (entities == null) return List.of();
        return entities.stream()
                .map(entity -> toResourceFromEntity(entity, artists))
                .collect(Collectors.toList());
    }
}
