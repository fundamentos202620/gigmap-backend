package com.staybits.gigmapapi.analytics.interfaces.rest.transform;

import com.staybits.gigmapapi.analytics.domain.model.commands.CreateAnalyticsEventCommand;
import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;
import com.staybits.gigmapapi.analytics.interfaces.rest.resources.CreateAnalyticsEventResource;

public class CreateAnalyticsEventCommandFromResourceAssembler {
    public static CreateAnalyticsEventCommand toCommandFromResource(CreateAnalyticsEventResource resource) {
        return new CreateAnalyticsEventCommand(
                AnalyticsEventType.valueOf(resource.eventType().toUpperCase()),
                resource.userId(),
                resource.metadata());
    }
}
