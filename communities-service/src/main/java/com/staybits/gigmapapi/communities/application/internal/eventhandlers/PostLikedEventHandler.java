package com.staybits.gigmapapi.communities.application.internal.eventhandlers;

import org.springframework.transaction.event.TransactionalEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.staybits.gigmapapi.communities.domain.events.PostLikedEvent;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.NotificationsContextFacade;

/**
 * Requests the notification once the post is stored. A failure is logged and does
 * not affect the operation.
 */
@Service
public class PostLikedEventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(PostLikedEventHandler.class);
    private final NotificationsContextFacade notificationsContextFacade;

    public PostLikedEventHandler(NotificationsContextFacade notificationsContextFacade) {
        this.notificationsContextFacade = notificationsContextFacade;
    }

    @TransactionalEventListener(value = PostLikedEvent.class, fallbackExecution = true)
    public void handle(PostLikedEvent event) {
        try {
            this.notificationsContextFacade.notifyUserOfPostLike(event.getAuthorId(), event.getLikerUsername(),
                    event.getPostId());
        } catch (RuntimeException e) {
            LOGGER.warn("Could not request the notification of post {}: {}", event.getPostId(), e.getMessage());
        }
    }
}
