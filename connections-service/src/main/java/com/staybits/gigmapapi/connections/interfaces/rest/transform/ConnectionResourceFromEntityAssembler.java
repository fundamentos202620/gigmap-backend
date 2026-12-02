package com.staybits.gigmapapi.connections.interfaces.rest.transform;

import java.util.Map;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.connections.domain.model.aggregates.Connection;
import com.staybits.gigmapapi.connections.interfaces.rest.resources.ConnectionResource;

import java.util.List;

public class ConnectionResourceFromEntityAssembler {
    public static ConnectionResource toResourceFromEntity(Connection entity, Long currentUserId, Map<Long, UserReference> users) {
        if (entity == null) return null;
        Long otherId = entity.getOtherUserId(currentUserId);
        UserReference other = users.get(otherId);
        return new ConnectionResource(
                entity.getId(),
                otherId,
                other != null ? other.username() : null,
                other != null ? other.image() : null,
                entity.getCreatedAt() != null ? entity.getCreatedAt().toString() : null
        );
    }

    public static List<ConnectionResource> toResourcesFromEntities(List<Connection> entities, Long currentUserId, Map<Long, UserReference> users) {
        return entities.stream()
                .map(connection -> toResourceFromEntity(connection, currentUserId, users))
                .toList();
    }
}
