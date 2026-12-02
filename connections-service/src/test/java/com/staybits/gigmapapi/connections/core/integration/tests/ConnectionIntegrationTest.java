package com.staybits.gigmapapi.connections.core.integration.tests;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.connections.support.UserReferences;
import com.staybits.gigmapapi.connections.interfaces.rest.ConnectionsController;
import com.staybits.gigmapapi.connections.interfaces.rest.resources.ConnectionRequestResource;
import com.staybits.gigmapapi.connections.interfaces.rest.resources.ConnectionResource;
import com.staybits.gigmapapi.connections.interfaces.rest.resources.CreateConnectionRequestResource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ConnectionIntegrationTest {

    @Autowired
    private ConnectionsController connectionsController;

    @MockitoBean
    private UsersContextFacade usersContextFacade;

    private UserReference createFan(String suffix) {
        return UserReferences.register(usersContextFacade, "FAN");
    }

    @Test
    void testCreateAndAcceptConnectionRequest() {
        UserReference fan1 = createFan(UUID.randomUUID().toString().substring(0, 8));
        UserReference fan2 = createFan(UUID.randomUUID().toString().substring(0, 8));

        ResponseEntity<ConnectionRequestResource> createResponse = connectionsController.createRequest(
                fan1.id(), new CreateConnectionRequestResource(fan2.id()));

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());
        assertEquals("PENDING", createResponse.getBody().status());

        Long requestId = createResponse.getBody().id();

        ResponseEntity<ConnectionResource> acceptResponse = connectionsController.acceptRequest(requestId, fan2.id());

        assertEquals(HttpStatus.OK, acceptResponse.getStatusCode());
        assertNotNull(acceptResponse.getBody());

        ResponseEntity<Boolean> checkResponse = connectionsController.areConnected(fan1.id(), fan2.id());
        assertTrue(checkResponse.getBody());
    }

    @Test
    void testRejectConnectionRequest() {
        UserReference fan1 = createFan(UUID.randomUUID().toString().substring(0, 8));
        UserReference fan2 = createFan(UUID.randomUUID().toString().substring(0, 8));

        ResponseEntity<ConnectionRequestResource> createResponse = connectionsController.createRequest(
                fan1.id(), new CreateConnectionRequestResource(fan2.id()));
        Long requestId = createResponse.getBody().id();

        ResponseEntity<Void> rejectResponse = connectionsController.rejectRequest(requestId);

        assertEquals(HttpStatus.OK, rejectResponse.getStatusCode());

        ResponseEntity<Boolean> checkResponse = connectionsController.areConnected(fan1.id(), fan2.id());
        assertFalse(checkResponse.getBody());
    }

    @Test
    void testCannotRequestSelf() {
        UserReference fan = createFan(UUID.randomUUID().toString().substring(0, 8));

        assertThrows(IllegalArgumentException.class,
                () -> connectionsController.createRequest(fan.id(), new CreateConnectionRequestResource(fan.id())));
    }

    @Test
    void testCannotDuplicateRequest() {
        UserReference fan1 = createFan(UUID.randomUUID().toString().substring(0, 8));
        UserReference fan2 = createFan(UUID.randomUUID().toString().substring(0, 8));

        connectionsController.createRequest(fan1.id(), new CreateConnectionRequestResource(fan2.id()));

        assertThrows(IllegalArgumentException.class,
                () -> connectionsController.createRequest(fan1.id(), new CreateConnectionRequestResource(fan2.id())));
    }

    @Test
    void testCannotRequestIfAlreadyConnected() {
        UserReference fan1 = createFan(UUID.randomUUID().toString().substring(0, 8));
        UserReference fan2 = createFan(UUID.randomUUID().toString().substring(0, 8));

        ResponseEntity<ConnectionRequestResource> createResponse = connectionsController.createRequest(
                fan1.id(), new CreateConnectionRequestResource(fan2.id()));
        connectionsController.acceptRequest(createResponse.getBody().id(), fan2.id());

        assertThrows(IllegalArgumentException.class,
                () -> connectionsController.createRequest(fan1.id(), new CreateConnectionRequestResource(fan2.id())));
    }

    @Test
    void testGetUserConnections() {
        UserReference fan1 = createFan(UUID.randomUUID().toString().substring(0, 8));
        UserReference fan2 = createFan(UUID.randomUUID().toString().substring(0, 8));

        ResponseEntity<ConnectionRequestResource> createResponse = connectionsController.createRequest(
                fan1.id(), new CreateConnectionRequestResource(fan2.id()));
        connectionsController.acceptRequest(createResponse.getBody().id(), fan2.id());

        ResponseEntity<List<ConnectionResource>> fan1Connections = connectionsController.getUserConnections(fan1.id());
        assertEquals(HttpStatus.OK, fan1Connections.getStatusCode());
        assertNotNull(fan1Connections.getBody());
        assertEquals(1, fan1Connections.getBody().size());
        assertEquals(fan2.id(), fan1Connections.getBody().get(0).connectedUserId());

        ResponseEntity<List<ConnectionResource>> fan2Connections = connectionsController.getUserConnections(fan2.id());
        assertEquals(HttpStatus.OK, fan2Connections.getStatusCode());
        assertEquals(1, fan2Connections.getBody().size());
        assertEquals(fan1.id(), fan2Connections.getBody().get(0).connectedUserId());
    }

    @Test
    void testIncomingRequests() {
        UserReference fan1 = createFan(UUID.randomUUID().toString().substring(0, 8));
        UserReference fan2 = createFan(UUID.randomUUID().toString().substring(0, 8));

        connectionsController.createRequest(fan1.id(), new CreateConnectionRequestResource(fan2.id()));

        ResponseEntity<List<ConnectionRequestResource>> incoming = connectionsController.getIncomingRequests(fan2.id());
        assertEquals(HttpStatus.OK, incoming.getStatusCode());
        assertNotNull(incoming.getBody());
        assertEquals(1, incoming.getBody().size());
        assertEquals(fan1.id(), incoming.getBody().get(0).requesterId());
    }

    @Test
    void testOutgoingRequests() {
        UserReference fan1 = createFan("1");
        UserReference fan2 = createFan("2");

        connectionsController.createRequest(fan1.id(), new CreateConnectionRequestResource(fan2.id()));

        var outgoing = connectionsController.getOutgoingRequests(fan1.id());
        assertEquals(HttpStatus.OK, outgoing.getStatusCode());
        assertEquals(fan2.id(), outgoing.getBody().get(0).targetId());
        assertEquals(HttpStatus.NOT_FOUND, connectionsController.getOutgoingRequests(fan2.id()).getStatusCode());
    }
}
