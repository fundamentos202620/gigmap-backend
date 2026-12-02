package com.staybits.gigmapapi.connections.infrastructure.rest;

import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceRestClientFactory;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Anti-corruption adapter that reads users from the IAM microservice over REST.
 */
@Component
public class RestUsersContextFacadeAdapter implements UsersContextFacade {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestUsersContextFacadeAdapter.class);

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

    @Override
    public Map<Long, UserReference> findByIds(Collection<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        Set<Long> distinctIds = new TreeSet<>(userIds);
        try {
            UserReference[] users = restClient.get()
                    .uri(uri -> uri.path("/api/v1/users").queryParam("ids", distinctIds.toArray()).build())
                    .retrieve()
                    .body(UserReference[].class);
            return users == null ? Map.of() : Arrays.stream(users)
                    .collect(Collectors.toMap(UserReference::id, Function.identity()));
        } catch (RestClientException e) {
            LOGGER.warn("IAM service is unavailable, serving a response without user details: {}", e.getMessage());
            return Map.of();
        }
    }
}
