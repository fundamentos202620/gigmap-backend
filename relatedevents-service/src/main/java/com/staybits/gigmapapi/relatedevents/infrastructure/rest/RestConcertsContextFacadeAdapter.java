package com.staybits.gigmapapi.relatedevents.infrastructure.rest;

import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.ConcertsContextFacade;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceRestClientFactory;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Anti-corruption adapter that queries the concerts microservice over REST.
 */
@Component
public class RestConcertsContextFacadeAdapter implements ConcertsContextFacade {

    private final RestClient restClient;

    public RestConcertsContextFacadeAdapter(@Value("${CONCERTS_SERVICE_URL:http://localhost:8085}") String baseUrl) {
        this.restClient = ServiceRestClientFactory.create(baseUrl);
    }

    @Override
    public boolean existsById(Long concertId) {
        try {
            restClient.get()
                    .uri("/api/v1/concerts/{concertId}", concertId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Concerts service is unavailable", e);
        }
    }
}
