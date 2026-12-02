package com.staybits.gigmapapi.analytics.domain.services;

import com.staybits.gigmapapi.analytics.domain.model.aggregates.AnalyticsEvent;
import com.staybits.gigmapapi.analytics.domain.model.queries.CountAnalyticsEventsQuery;
import com.staybits.gigmapapi.analytics.domain.model.queries.GetExternalLinkClicksQuery;
import java.util.List;

public interface AnalyticsEventQueryService {
    long handle(CountAnalyticsEventsQuery query);

    List<AnalyticsEvent> handle(GetExternalLinkClicksQuery query);
}
