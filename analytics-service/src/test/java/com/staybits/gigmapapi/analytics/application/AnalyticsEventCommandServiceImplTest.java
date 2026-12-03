package com.staybits.gigmapapi.analytics.application;

import com.staybits.gigmapapi.analytics.application.internal.commandservices.AnalyticsEventCommandServiceImpl;
import com.staybits.gigmapapi.analytics.domain.model.aggregates.AnalyticsEvent;
import com.staybits.gigmapapi.analytics.domain.model.commands.CreateAnalyticsEventCommand;
import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;
import com.staybits.gigmapapi.analytics.infrastructure.persistence.jpa.repositories.AnalyticsEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsEventCommandServiceImplTest {

    @Mock
    AnalyticsEventRepository analyticsEventRepository;

    @InjectMocks
    AnalyticsEventCommandServiceImpl service;

    @Test
    void storesTheEvent() {
        when(analyticsEventRepository.save(any(AnalyticsEvent.class))).thenAnswer(i -> i.getArgument(0));

        var event = service.handle(new CreateAnalyticsEventCommand(AnalyticsEventType.MAP_VIEWED, 1L, "lima"));

        assertEquals(AnalyticsEventType.MAP_VIEWED, event.getEventType());
        assertEquals(1L, event.getUserId());
        assertEquals("lima", event.getMetadata());
    }
}
