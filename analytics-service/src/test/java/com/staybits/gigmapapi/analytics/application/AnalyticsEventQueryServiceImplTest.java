package com.staybits.gigmapapi.analytics.application;

import com.staybits.gigmapapi.analytics.application.internal.queryservices.AnalyticsEventQueryServiceImpl;
import com.staybits.gigmapapi.analytics.domain.model.aggregates.AnalyticsEvent;
import com.staybits.gigmapapi.analytics.domain.model.queries.CountAnalyticsEventsQuery;
import com.staybits.gigmapapi.analytics.domain.model.queries.GetExternalLinkClicksQuery;
import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;
import com.staybits.gigmapapi.analytics.infrastructure.persistence.jpa.repositories.AnalyticsEventRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsEventQueryServiceImplTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 1, 0, 0);
    private static final LocalDateTime END = START.plusDays(30);

    @Mock
    AnalyticsEventRepository analyticsEventRepository;

    @InjectMocks
    AnalyticsEventQueryServiceImpl service;

    @Test
    void countsEventsOfTheRequestedTypeAndWindow() {
        when(analyticsEventRepository.countByUserIdAndEventTypeAndCreatedAtBetween(
                1L, AnalyticsEventType.ARTIST_FOLLOWED, START, END)).thenReturn(3L);

        assertEquals(3L, service.handle(
                new CountAnalyticsEventsQuery(1L, AnalyticsEventType.ARTIST_FOLLOWED, START, END)));
    }

    @Test
    void listsOnlyExternalLinkClicks() {
        var click = new AnalyticsEvent(AnalyticsEventType.EXTERNAL_LINK_CLICKED, 1L, "spotify");
        when(analyticsEventRepository.findByUserIdAndEventTypeAndCreatedAtBetween(
                1L, AnalyticsEventType.EXTERNAL_LINK_CLICKED, START, END)).thenReturn(List.of(click));

        assertEquals(List.of(click), service.handle(new GetExternalLinkClicksQuery(1L, START, END)));
    }
}
