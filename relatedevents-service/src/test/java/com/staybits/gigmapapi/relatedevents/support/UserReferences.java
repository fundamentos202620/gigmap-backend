package com.staybits.gigmapapi.relatedevents.support;

import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UsersContextFacade;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Test data for users owned by the IAM microservice.
 */
public final class UserReferences {

    private static final AtomicLong SEQUENCE = new AtomicLong(1000);

    private UserReferences() {
    }

    public static UserReference fan(Long id) {
        return user(id, "FAN");
    }

    public static UserReference artist(Long id) {
        return user(id, "ARTIST");
    }

    /** Registers a new user in the mocked IAM facade. */
    public static UserReference register(UsersContextFacade facade, String role) {
        var user = user(SEQUENCE.incrementAndGet(), role);
        Mockito.when(facade.findById(user.id())).thenReturn(Optional.of(user));
        return user;
    }

    private static UserReference user(Long id, String role) {
        return new UserReference(id, "user" + id + "@example.com", "user" + id, "User " + id, role,
                null, null, null, null, null, null, null);
    }
}
