package com.staybits.gigmapapi.communities.application.internal.eventhandlers;

import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.NotificationsContextFacade;
import com.staybits.gigmapapi.communities.domain.events.PostCreatedEvent;
import com.staybits.gigmapapi.communities.domain.events.PostLikedEvent;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostEventHandlersTest {

    @Mock
    NotificationsContextFacade notificationsContextFacade;

    @Test
    void requestsTheNotificationOfANewPost() {
        new PostCreatedEventHandler(notificationsContextFacade)
                .handle(new PostCreatedEvent(7L, "Hola", "Rock Fans", "user1", 1L));

        verify(notificationsContextFacade).notifyAllUsersOfNewPost(7L, "Hola", "Rock Fans", "user1", 1L);
    }

    @Test
    void requestsTheNotificationOfALike() {
        new PostLikedEventHandler(notificationsContextFacade).handle(new PostLikedEvent(7L, "user1", 2L));

        verify(notificationsContextFacade).notifyUserOfPostLike(2L, "user1", 7L);
    }

    @Test
    void aNotificationFailureDoesNotPropagate() {
        var failure = new ServiceUnavailableException("down", null);
        doThrow(failure).when(notificationsContextFacade).notifyAllUsersOfNewPost(any(), any(), any(), any(), any());
        doThrow(failure).when(notificationsContextFacade).notifyUserOfPostLike(any(), any(), any());

        assertDoesNotThrow(() -> new PostCreatedEventHandler(notificationsContextFacade)
                .handle(new PostCreatedEvent(7L, "Hola", "Rock Fans", "user1", 1L)));
        assertDoesNotThrow(() -> new PostLikedEventHandler(notificationsContextFacade)
                .handle(new PostLikedEvent(7L, "user1", 2L)));
    }
}
