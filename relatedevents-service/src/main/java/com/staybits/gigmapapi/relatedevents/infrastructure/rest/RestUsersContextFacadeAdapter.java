package com.staybits.gigmapapi.relatedevents.infrastructure.rest;

import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceRestClientFactory;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/**
 * Anti-corruption adapter that reads users from the IAM microservice over REST.
 */
@Component
public class RestUsersContextFacadeAdapter implements UsersContextFacade {

    private final RestClient restClient;

    public RestUsersContextFacadeAdapter(@Value("${IAM_SERVICE_URL:http://localhost:8084}") String baseUrl) {
        this.restClient = ServiceRestClientFactory.create(baseUrl);
    }

    @Override
    public Optional<UserReference> findById(Long userId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/api/v1/users/{userId}", userId)
                    .retrieve()
                    .body(UserReference.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("IAM service is unavailable", e);
        }
    }
}
