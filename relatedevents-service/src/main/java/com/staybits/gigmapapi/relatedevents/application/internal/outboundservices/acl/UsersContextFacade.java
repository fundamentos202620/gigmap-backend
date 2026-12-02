package com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl;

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
}
