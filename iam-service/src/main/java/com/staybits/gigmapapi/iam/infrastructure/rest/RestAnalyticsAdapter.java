package com.staybits.gigmapapi.iam.infrastructure.rest;

import com.staybits.gigmapapi.iam.application.internal.outboundservices.AnalyticsEventType;
import com.staybits.gigmapapi.iam.application.internal.outboundservices.AnalyticsPort;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceRestClientFactory;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Anti-corruption adapter that queries the analytics microservice over REST.
 */
@Component
public class RestAnalyticsAdapter implements AnalyticsPort {

    private final RestClient restClient;

    public RestAnalyticsAdapter(@Value("${ANALYTICS_SERVICE_URL:http://localhost:8082}") String baseUrl) {
        this.restClient = ServiceRestClientFactory.create(baseUrl);
    }

    @Override
    public long countEvents(Long userId, AnalyticsEventType eventType, LocalDateTime start, LocalDateTime end) {
        try {
            Long count = restClient.get()
                    .uri(uri -> uri.path("/api/v1/analytics/count")
                            .queryParam("userId", userId)
                            .queryParam("eventType", eventType.name())
                            .queryParam("start", start.toString())
                            .queryParam("end", end.toString())
                            .build())
                    .retrieve()
                    .body(Long.class);
            return count == null ? 0L : count;
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Analytics service is unavailable", e);
        }
    }

    @Override
    public List<String> findExternalLinkMetadata(Long userId, LocalDateTime start, LocalDateTime end) {
        try {
            String[] metadata = restClient.get()
                    .uri(uri -> uri.path("/api/v1/analytics/external-link-clicks")
                            .queryParam("userId", userId)
                            .queryParam("start", start.toString())
                            .queryParam("end", end.toString())
                            .build())
                    .retrieve()
                    .body(String[].class);
            return metadata == null ? List.of() : List.of(metadata);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Analytics service is unavailable", e);
        }
    }
}
