package com.staybits.gigmapapi.connections.application;

import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.connections.support.UserReferences;
import com.staybits.gigmapapi.connections.domain.model.aggregates.Connection;
import com.staybits.gigmapapi.connections.domain.model.aggregates.ConnectionRequest;
import com.staybits.gigmapapi.connections.domain.model.commands.AcceptConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.commands.CreateConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.commands.RejectConnectionRequestCommand;
import com.staybits.gigmapapi.connections.domain.model.valueobjects.ConnectionRequestStatus;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRepository;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionCommandServiceImplTest {

    @Mock
    ConnectionRequestRepository connectionRequestRepository;

    @Mock
    ConnectionRepository connectionRepository;

    @Mock
    UsersContextFacade usersContextFacade;

    @InjectMocks
    ConnectionCommandServiceImpl connectionCommandService;

    @Test
    void Test_CreateRequest_Success() {
        UserReference requester = UserReferences.fan(1L);
        UserReference target = UserReferences.fan(2L);

        when(connectionRepository.areConnected(1L, 2L)).thenReturn(false);
        when(connectionRequestRepository.existsByRequesterIdAndTargetIdAndStatus(1L, 2L, ConnectionRequestStatus.PENDING)).thenReturn(false);
        when(usersContextFacade.findById(1L)).thenReturn(Optional.of(requester));
        when(usersContextFacade.findById(2L)).thenReturn(Optional.of(target));

        ConnectionRequest requestToSave = new ConnectionRequest(requester.id(), target.id());
        when(connectionRequestRepository.save(any(ConnectionRequest.class))).thenReturn(requestToSave);

        var result = connectionCommandService.createRequest(new CreateConnectionRequestCommand(1L, 2L));

        assertNotNull(result);
        assertEquals(ConnectionRequestStatus.PENDING, result.getStatus());
        assertEquals(requester.id(), result.getRequesterId());
        assertEquals(target.id(), result.getTargetId());
    }

    @Test
    void Test_CreateRequest_SelfRequest_Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> connectionCommandService.createRequest(new CreateConnectionRequestCommand(1L, 1L)));
    }

    @Test
    void Test_CreateRequest_AlreadyConnected_Throws() {
        when(connectionRepository.areConnected(1L, 2L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> connectionCommandService.createRequest(new CreateConnectionRequestCommand(1L, 2L)));
    }

    @Test
    void Test_CreateRequest_DuplicatePending_Throws() {
        when(connectionRepository.areConnected(1L, 2L)).thenReturn(false);
        when(connectionRequestRepository.existsByRequesterIdAndTargetIdAndStatus(1L, 2L, ConnectionRequestStatus.PENDING)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> connectionCommandService.createRequest(new CreateConnectionRequestCommand(1L, 2L)));
    }

    @Test
    void Test_AcceptRequest_Success() {
        UserReference requester = UserReferences.fan(3L);
        UserReference target = UserReferences.fan(5L);

        ConnectionRequest request = new ConnectionRequest(requester.id(), target.id());
        when(connectionRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(connectionRequestRepository.save(any(ConnectionRequest.class))).thenReturn(request);
        when(connectionRepository.save(any(Connection.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = connectionCommandService.acceptRequest(new AcceptConnectionRequestCommand(1L, 5L));

        assertNotNull(result);
        assertEquals(ConnectionRequestStatus.ACCEPTED, request.getStatus());
        verify(connectionRequestRepository).save(request);
        verify(connectionRepository).save(any(Connection.class));
    }

    @Test
    void Test_AcceptRequest_NotFound_Throws() {
        when(connectionRequestRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> connectionCommandService.acceptRequest(new AcceptConnectionRequestCommand(999L, 5L)));
    }

    @Test
    void Test_RejectRequest_Success() {
        UserReference requester = UserReferences.fan(3L);
        UserReference target = UserReferences.fan(5L);
        ConnectionRequest request = new ConnectionRequest(requester.id(), target.id());

        when(connectionRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(connectionRequestRepository.save(any(ConnectionRequest.class))).thenReturn(request);

        connectionCommandService.rejectRequest(new RejectConnectionRequestCommand(1L));

        assertEquals(ConnectionRequestStatus.REJECTED, request.getStatus());
        verify(connectionRequestRepository).save(request);
    }

    @Test
    void Test_RejectRequest_NotFound_Throws() {
        when(connectionRequestRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> connectionCommandService.rejectRequest(new RejectConnectionRequestCommand(999L)));
    }

    @Test
    void Test_CreateRequest_ReversePending_Throws() {
        when(connectionRequestRepository.existsByRequesterIdAndTargetIdAndStatus(1L, 2L, ConnectionRequestStatus.PENDING)).thenReturn(false);
        when(connectionRequestRepository.existsByRequesterIdAndTargetIdAndStatus(2L, 1L, ConnectionRequestStatus.PENDING)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> connectionCommandService.createRequest(new CreateConnectionRequestCommand(1L, 2L)));
    }

    @Test
    void Test_AcceptRequest_ByRequester_Throws() {
        when(connectionRequestRepository.findById(1L)).thenReturn(Optional.of(new ConnectionRequest(3L, 5L)));

        assertThrows(IllegalArgumentException.class,
                () -> connectionCommandService.acceptRequest(new AcceptConnectionRequestCommand(1L, 3L)));

        verify(connectionRepository, never()).save(any());
    }

    @Test
    void Test_AcceptRequest_NotPending_Throws() {
        ConnectionRequest request = new ConnectionRequest(3L, 5L);
        request.reject();
        when(connectionRequestRepository.findById(1L)).thenReturn(Optional.of(request));

        assertThrows(IllegalArgumentException.class,
                () -> connectionCommandService.acceptRequest(new AcceptConnectionRequestCommand(1L, 5L)));
    }
}
