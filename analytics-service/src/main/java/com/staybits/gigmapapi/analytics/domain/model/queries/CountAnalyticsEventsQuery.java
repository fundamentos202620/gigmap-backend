package com.staybits.gigmapapi.analytics.domain.model.queries;

import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;
import java.time.LocalDateTime;

public record CountAnalyticsEventsQuery(Long userId, AnalyticsEventType eventType, LocalDateTime start, LocalDateTime end) {
}
