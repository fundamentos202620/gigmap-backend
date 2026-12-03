package com.staybits.gigmapapi.connections.application.internal.outboundservices.acl;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * Port used by other contexts to read users owned by the IAM microservice.
 */
public interface UsersContextFacade {

    /**
     * Finds a user that a use case requires.
     *
     * @throws com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException if IAM cannot answer
     */
    Optional<UserReference> findById(Long userId);

    /**
     * Finds the users needed to enrich a response, indexed by id. Returns an
     * empty map if IAM cannot answer, so that reads can be served partially.
     */
    Map<Long, UserReference> findByIds(Collection<Long> userIds);
}
