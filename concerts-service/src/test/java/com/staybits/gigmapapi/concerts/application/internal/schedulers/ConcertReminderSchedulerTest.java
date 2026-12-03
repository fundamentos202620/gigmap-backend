package com.staybits.gigmapapi.concerts.application.internal.schedulers;

import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.concerts.support.UserReferences;
import com.staybits.gigmapapi.concerts.domain.model.aggregates.Concert;
import com.staybits.gigmapapi.concerts.domain.model.entities.Platform;
import com.staybits.gigmapapi.concerts.domain.model.entities.Venue;
import com.staybits.gigmapapi.concerts.domain.model.valueobjects.ConcertStatus;
import com.staybits.gigmapapi.concerts.domain.model.valueobjects.Genre;
import com.staybits.gigmapapi.concerts.infrastructure.persistence.jpa.repositories.ConcertRepository;
import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.NotificationsContextFacade;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.mockito.ArgumentCaptor;
import org.springframework.scheduling.support.CronExpression;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcertReminderSchedulerTest {

    @Mock
    ConcertRepository concertRepository;

    @Mock
    NotificationsContextFacade notificationsContextFacade;

    @InjectMocks
    ConcertReminderScheduler concertReminderScheduler;

    @Test
    void checkAndSendReminders() {
        BigDecimal latitud = new BigDecimal(100);
        BigDecimal longitud = new BigDecimal(100);

        Venue venue = new Venue("Estadio Nacional",latitud,longitud, "Lima",5000);
        Platform platform = new Platform("YouTube", "img");
        UserReference artist = UserReferences.artist(1L);

        UserReference attendee = UserReferences.fan(2L);

        Concert concert = new Concert(
                "Concert Test",
                LocalDateTime.now().plusHours(23),
                "Descripcion",
                "img",
                venue,
                ConcertStatus.PUBLICADO,
                artist.id(),
                Genre.ROCK,
                platform
        );

        concert.getAttendees().add(attendee.id());

        when(concertRepository.findByDatehourGreaterThanEqualAndDatehourLessThan(any(), any()))
                .thenReturn(List.of(concert));

        concertReminderScheduler.checkAndSendReminders();

        verify(notificationsContextFacade, times(1))
                .sendConcertReminder(
                        any(),
                        any(),
                        eq("Concert Test"),
                        eq("Estadio Nacional"),
                        any()
                );
    }

    @Test
    void aFailedReminderDoesNotStopTheRemainingOnes() {
        Concert concert = new Concert("Concert Test", LocalDateTime.now().plusHours(23), "Descripcion", "img",
                new Venue("Estadio Nacional", BigDecimal.ONE, BigDecimal.ONE, "Lima", 5000),
                ConcertStatus.PUBLICADO, 1L, Genre.ROCK, new Platform("YouTube", "img"));
        concert.getAttendees().addAll(List.of(2L, 3L));
        when(concertRepository.findByDatehourGreaterThanEqualAndDatehourLessThan(any(), any()))
                .thenReturn(List.of(concert));
        doThrow(new IllegalStateException("down")).when(notificationsContextFacade)
                .sendConcertReminder(eq(2L), any(), any(), any(), any());

        assertDoesNotThrow(() -> concertReminderScheduler.checkAndSendReminders());

        verify(notificationsContextFacade).sendConcertReminder(eq(3L), any(), any(), any(), any());
    }

    @Test
    void usesAnHourlyWindowAlignedWithTheSchedule() throws Exception {
        var start = ArgumentCaptor.forClass(LocalDateTime.class);
        var end = ArgumentCaptor.forClass(LocalDateTime.class);

        concertReminderScheduler.checkAndSendReminders();

        verify(concertRepository)
                .findByDatehourGreaterThanEqualAndDatehourLessThan(start.capture(), end.capture());
        assertEquals(0, start.getValue().getMinute());
        assertEquals(start.getValue().plusHours(1), end.getValue());

        var cron = ConcertReminderScheduler.class.getMethod("checkAndSendReminders")
                .getAnnotation(org.springframework.scheduling.annotation.Scheduled.class).cron();
        var firstRun = CronExpression.parse(cron).next(LocalDateTime.of(2030, 1, 1, 10, 30));
        assertEquals(LocalDateTime.of(2030, 1, 1, 11, 0), firstRun);
        assertEquals(firstRun.plusHours(1), CronExpression.parse(cron).next(firstRun));
    }
}
