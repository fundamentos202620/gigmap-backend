package com.staybits.gigmapapi.connections.application;

import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.connections.domain.model.aggregates.Connection;
import com.staybits.gigmapapi.connections.domain.model.aggregates.ConnectionRequest;
import com.staybits.gigmapapi.connections.domain.model.commands.AcceptConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.commands.CreateConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.commands.RejectConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.valueobjects.ConnectionRequestStatus;
import com.staybits.gigmapapi.connections.domain.services.ConnectionCommandService;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRepository;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class ConnectionCommandServiceImpl implements ConnectionCommandService {

    private final ConnectionRequestRepository connectionRequestRepository;
    private final ConnectionRepository connectionRepository;
    private final UsersContextFacade usersContextFacade;

    public ConnectionCommandServiceImpl(ConnectionRequestRepository connectionRequestRepository,
            ConnectionRepository connectionRepository,
            UsersContextFacade usersContextFacade) {
        this.connectionRequestRepository = connectionRequestRepository;
        this.connectionRepository = connectionRepository;
        this.usersContextFacade = usersContextFacade;
    }

    @Override
    @Transactional
    public ConnectionRequest createRequest(CreateConnectionRequestCommand command) {
        if (command.targetId() == null) {
            throw new IllegalArgumentException("Target id is required");
        }
        if (command.requesterId().equals(command.targetId())) {
            throw new IllegalArgumentException("Cannot create connection request to yourself");
        }

        if (connectionRepository.areConnected(command.requesterId(), command.targetId())) {
            throw new IllegalArgumentException("Users are already connected");
        }

        if (hasPendingRequest(command.requesterId(), command.targetId())
                || hasPendingRequest(command.targetId(), command.requesterId())) {
            throw new IllegalArgumentException("A pending request already exists between these users");
        }

        UserReference requester = usersContextFacade.findById(command.requesterId())
                .orElseThrow(() -> new IllegalArgumentException("Requester not found"));
        UserReference target = usersContextFacade.findById(command.targetId())
                .orElseThrow(() -> new IllegalArgumentException("Target not found"));

        var request = new ConnectionRequest(requester.id(), target.id());
        return connectionRequestRepository.save(request);
    }

    @Override
    @Transactional
    public Connection acceptRequest(AcceptConnectionRequestCommand command) {
        var request = connectionRequestRepository.findById(command.requestId())
                .orElseThrow(() -> new IllegalArgumentException("Connection request not found"));

        if (!request.getTargetId().equals(command.userId())) {
            throw new IllegalArgumentException("Only the target user can accept the connection request");
        }
        if (!request.isPending()) {
            throw new IllegalArgumentException("Connection request is not PENDING");
        }

        request.accept();
        connectionRequestRepository.save(request);

        var connection = Connection.createFrom(request);
        return connectionRepository.save(connection);
    }

    @Override
    @Transactional
    public void rejectRequest(RejectConnectionRequestCommand command) {
        var request = connectionRequestRepository.findById(command.requestId())
                .orElseThrow(() -> new IllegalArgumentException("Connection request not found"));

        if (!request.isPending()) {
            throw new IllegalArgumentException("Connection request is not PENDING");
        }

        request.reject();
        connectionRequestRepository.save(request);
    }

    private boolean hasPendingRequest(Long requesterId, Long targetId) {
        return connectionRequestRepository.existsByRequesterIdAndTargetIdAndStatus(
                requesterId, targetId, ConnectionRequestStatus.PENDING);
    }
}
