package com.staybits.gigmapapi.analytics.infrastructure.rest;

import com.staybits.gigmapapi.analytics.application.internal.outboundservices.AnalyticsPort;
import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class RestAnalyticsAdapter implements AnalyticsPort {

    private final RestClient restClient;

    public RestAnalyticsAdapter(@Value("${ANALYTICS_SERVICE_URL:http://localhost:8082}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public long countEvents(Long userId, AnalyticsEventType eventType, LocalDateTime start, LocalDateTime end) {
        Long count = authorized(restClient.get()
                .uri(uri -> uri.path("/api/v1/analytics/count")
                        .queryParam("userId", userId)
                        .queryParam("eventType", eventType.name())
                        .queryParam("start", start.toString())
                        .queryParam("end", end.toString())
                        .build()))
                .retrieve()
                .body(Long.class);
        return count == null ? 0L : count;
    }

    @Override
    public List<String> findExternalLinkMetadata(Long userId, LocalDateTime start, LocalDateTime end) {
        String[] metadata = authorized(restClient.get()
                .uri(uri -> uri.path("/api/v1/analytics/external-link-clicks")
                        .queryParam("userId", userId)
                        .queryParam("start", start.toString())
                        .queryParam("end", end.toString())
                        .build()))
                .retrieve()
                .body(String[].class);
        return metadata == null ? List.of() : List.of(metadata);
    }

    private RestClient.RequestHeadersSpec<?> authorized(RestClient.RequestHeadersSpec<?> request) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            String authorization = servletAttributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (authorization != null) {
                return request.header(HttpHeaders.AUTHORIZATION, authorization);
            }
        }
        return request;
    }
}
