package com.staybits.gigmapapi.analytics.domain.model.commands;

import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;

public record CreateAnalyticsEventCommand(AnalyticsEventType eventType, Long userId, String metadata) {
}
