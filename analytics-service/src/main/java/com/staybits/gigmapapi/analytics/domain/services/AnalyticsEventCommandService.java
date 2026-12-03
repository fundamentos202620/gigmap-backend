package com.staybits.gigmapapi.analytics.domain.services;

import com.staybits.gigmapapi.analytics.domain.model.aggregates.AnalyticsEvent;
import com.staybits.gigmapapi.analytics.domain.model.commands.CreateAnalyticsEventCommand;

public interface AnalyticsEventCommandService {
    AnalyticsEvent handle(CreateAnalyticsEventCommand command);
}
