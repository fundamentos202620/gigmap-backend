package com.staybits.gigmapapi.connections.application;

import com.staybits.gigmapapi.connections.domain.model.aggregates.Connection;
import com.staybits.gigmapapi.connections.domain.model.aggregates.ConnectionRequest;
import com.staybits.gigmapapi.connections.domain.model.valueobjects.ConnectionRequestStatus;
import com.staybits.gigmapapi.connections.domain.services.ConnectionQueryService;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRepository;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConnectionQueryServiceImpl implements ConnectionQueryService {

    private final ConnectionRequestRepository connectionRequestRepository;
    private final ConnectionRepository connectionRepository;

    public ConnectionQueryServiceImpl(ConnectionRequestRepository connectionRequestRepository,
            ConnectionRepository connectionRepository) {
        this.connectionRequestRepository = connectionRequestRepository;
        this.connectionRepository = connectionRepository;
    }

    @Override
    public List<ConnectionRequest> getPendingRequestsForUser(Long userId) {
        return connectionRequestRepository.findByTargetIdAndStatus(userId, ConnectionRequestStatus.PENDING);
    }

    @Override
    public List<ConnectionRequest> getPendingRequestsFromUser(Long userId) {
        return connectionRequestRepository.findByRequesterIdAndStatus(userId, ConnectionRequestStatus.PENDING);
    }

    @Override
    public List<Connection> getUserConnections(Long userId) {
        return connectionRepository.findByUserId(userId);
    }

    @Override
    public boolean areConnected(Long userId1, Long userId2) {
        return connectionRepository.areConnected(userId1, userId2);
    }
}
