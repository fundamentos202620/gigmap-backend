package com.staybits.gigmapapi.connections.domain.services;

import com.staybits.gigmapapi.connections.domain.model.aggregates.Connection;
import com.staybits.gigmapapi.connections.domain.model.aggregates.ConnectionRequest;

import java.util.List;

public interface ConnectionQueryService {
    /** Pending requests received by the user. */
    List<ConnectionRequest> getPendingRequestsForUser(Long userId);

    /** Pending requests sent by the user. */
    List<ConnectionRequest> getPendingRequestsFromUser(Long userId);

    List<Connection> getUserConnections(Long userId);

    boolean areConnected(Long userId1, Long userId2);
}
