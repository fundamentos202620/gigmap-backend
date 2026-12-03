package com.staybits.gigmapapi.analytics.application.internal.commandservices;

import com.staybits.gigmapapi.analytics.domain.model.aggregates.AnalyticsEvent;
import com.staybits.gigmapapi.analytics.domain.model.commands.CreateAnalyticsEventCommand;
import com.staybits.gigmapapi.analytics.domain.services.AnalyticsEventCommandService;
import com.staybits.gigmapapi.analytics.infrastructure.persistence.jpa.repositories.AnalyticsEventRepository;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsEventCommandServiceImpl implements AnalyticsEventCommandService {

    private final AnalyticsEventRepository analyticsEventRepository;

    public AnalyticsEventCommandServiceImpl(AnalyticsEventRepository analyticsEventRepository) {
        this.analyticsEventRepository = analyticsEventRepository;
    }

    @Override
    public AnalyticsEvent handle(CreateAnalyticsEventCommand command) {
        return analyticsEventRepository.save(
                new AnalyticsEvent(command.eventType(), command.userId(), command.metadata()));
    }
}
