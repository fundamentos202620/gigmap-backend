package com.staybits.gigmapapi.communities.application.internal.eventhandlers;

import org.springframework.transaction.event.TransactionalEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.staybits.gigmapapi.communities.domain.events.PostCreatedEvent;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.NotificationsContextFacade;

/**
 * Requests the notification once the post is stored. A failure is logged and does
 * not affect the operation.
 */
@Service
public class PostCreatedEventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(PostCreatedEventHandler.class);
    private final NotificationsContextFacade notificationsContextFacade;

    public PostCreatedEventHandler(NotificationsContextFacade notificationsContextFacade) {
        this.notificationsContextFacade = notificationsContextFacade;
    }

    @TransactionalEventListener(value = PostCreatedEvent.class, fallbackExecution = true)
    public void handle(PostCreatedEvent event) {
        try {
            this.notificationsContextFacade.notifyAllUsersOfNewPost(event.getPostId(), event.getPostContent(),
                    event.getCommunityName(), event.getUsername(), event.getUserId());
        } catch (RuntimeException e) {
            LOGGER.warn("Could not request the notification of post {}: {}", event.getPostId(), e.getMessage());
        }
    }
}
