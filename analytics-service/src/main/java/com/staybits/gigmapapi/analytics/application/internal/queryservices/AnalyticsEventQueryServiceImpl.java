package com.staybits.gigmapapi.analytics.application.internal.queryservices;

import com.staybits.gigmapapi.analytics.domain.model.aggregates.AnalyticsEvent;
import com.staybits.gigmapapi.analytics.domain.model.queries.CountAnalyticsEventsQuery;
import com.staybits.gigmapapi.analytics.domain.model.queries.GetExternalLinkClicksQuery;
import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;
import com.staybits.gigmapapi.analytics.domain.services.AnalyticsEventQueryService;
import com.staybits.gigmapapi.analytics.infrastructure.persistence.jpa.repositories.AnalyticsEventRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsEventQueryServiceImpl implements AnalyticsEventQueryService {

    private final AnalyticsEventRepository analyticsEventRepository;

    public AnalyticsEventQueryServiceImpl(AnalyticsEventRepository analyticsEventRepository) {
        this.analyticsEventRepository = analyticsEventRepository;
    }

    @Override
    public long handle(CountAnalyticsEventsQuery query) {
        return analyticsEventRepository.countByUserIdAndEventTypeAndCreatedAtBetween(
                query.userId(), query.eventType(), query.start(), query.end());
    }

    @Override
    public List<AnalyticsEvent> handle(GetExternalLinkClicksQuery query) {
        return analyticsEventRepository.findByUserIdAndEventTypeAndCreatedAtBetween(
                query.userId(), AnalyticsEventType.EXTERNAL_LINK_CLICKED, query.start(), query.end());
    }
}
