package com.staybits.gigmapapi.connections.application;

import com.staybits.gigmapapi.connections.domain.model.aggregates.ConnectionRequest;
import com.staybits.gigmapapi.connections.domain.model.valueobjects.ConnectionRequestStatus;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRepository;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConnectionQueryServiceImplTest {

    @Mock
    ConnectionRequestRepository connectionRequestRepository;

    @Mock
    ConnectionRepository connectionRepository;

    @InjectMocks
    ConnectionQueryServiceImpl connectionQueryService;

    @Test
    void returnsReceivedRequests() {
        var request = new ConnectionRequest(1L, 2L);
        when(connectionRequestRepository.findByTargetIdAndStatus(2L, ConnectionRequestStatus.PENDING))
                .thenReturn(List.of(request));

        assertEquals(List.of(request), connectionQueryService.getPendingRequestsForUser(2L));
    }

    @Test
    void returnsSentRequests() {
        var request = new ConnectionRequest(1L, 2L);
        when(connectionRequestRepository.findByRequesterIdAndStatus(1L, ConnectionRequestStatus.PENDING))
                .thenReturn(List.of(request));

        assertEquals(List.of(request), connectionQueryService.getPendingRequestsFromUser(1L));
    }

    @Test
    void checksWhetherUsersAreConnected() {
        when(connectionRepository.areConnected(1L, 2L)).thenReturn(true);

        assertTrue(connectionQueryService.areConnected(1L, 2L));
    }
}
