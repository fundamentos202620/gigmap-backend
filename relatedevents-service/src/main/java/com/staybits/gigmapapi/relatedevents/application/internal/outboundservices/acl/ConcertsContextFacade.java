package com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl;

/**
 * Port used by other contexts to query concerts owned by the concerts microservice.
 */
public interface ConcertsContextFacade {

    /**
     * @throws com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException if concerts cannot answer
     */
    boolean existsById(Long concertId);
}
