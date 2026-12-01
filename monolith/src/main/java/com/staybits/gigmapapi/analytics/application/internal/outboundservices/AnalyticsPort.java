package com.staybits.gigmapapi.analytics.application.internal.outboundservices;

import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;

import java.time.LocalDateTime;
import java.util.List;

public interface AnalyticsPort {
    long countEvents(Long userId, AnalyticsEventType eventType, LocalDateTime start, LocalDateTime end);
    List<String> findExternalLinkMetadata(Long userId, LocalDateTime start, LocalDateTime end);
}