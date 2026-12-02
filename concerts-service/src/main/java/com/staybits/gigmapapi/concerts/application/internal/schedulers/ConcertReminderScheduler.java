package com.staybits.gigmapapi.concerts.application.internal.schedulers;

import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.NotificationsContextFacade;
import com.staybits.gigmapapi.concerts.domain.model.aggregates.Concert;
import com.staybits.gigmapapi.concerts.infrastructure.persistence.jpa.repositories.ConcertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Reminds attendees about the concerts that take place within a day. It runs
 * hourly over consecutive one-hour windows, so that each concert is included once.
 */
@Component
public class ConcertReminderScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConcertReminderScheduler.class);

    private final ConcertRepository concertRepository;
    private final NotificationsContextFacade notificationsContextFacade;

    public ConcertReminderScheduler(ConcertRepository concertRepository,
            NotificationsContextFacade notificationsContextFacade) {
        this.concertRepository = concertRepository;
        this.notificationsContextFacade = notificationsContextFacade;
    }

    @Transactional(readOnly = true)
    @Scheduled(cron = "0 0 * * * *")
    public void checkAndSendReminders() {
        LocalDateTime startWindow = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).plusHours(23);
        List<Concert> upcomingConcerts = concertRepository
                .findByDatehourGreaterThanEqualAndDatehourLessThan(startWindow, startWindow.plusHours(1));

        for (Concert concert : upcomingConcerts) {
            for (Long attendeeId : concert.getAttendees()) {
                sendReminder(concert, attendeeId);
            }
        }
    }

    private void sendReminder(Concert concert, Long attendeeId) {
        try {
            notificationsContextFacade.sendConcertReminder(
                    attendeeId,
                    concert.getId(),
                    concert.getTitle(),
                    concert.getVenue().getName(),
                    concert.getDatehour());
        } catch (RuntimeException e) {
            LOGGER.warn("Could not send the reminder of concert {} to user {}: {}",
                    concert.getId(), attendeeId, e.getMessage());
        }
    }
}
