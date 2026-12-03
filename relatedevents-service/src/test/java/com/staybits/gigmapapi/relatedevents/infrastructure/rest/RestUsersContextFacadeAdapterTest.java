package com.staybits.gigmapapi.relatedevents.infrastructure.rest;

import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;

import static org.junit.jupiter.api.Assertions.*;

class RestUsersContextFacadeAdapterTest {

    private HttpServer server;
    private RestUsersContextFacadeAdapter adapter;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.start();
        adapter = new RestUsersContextFacadeAdapter("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void findsTheUser() {
        respond(200);

        assertEquals("ana", adapter.findById(5L).orElseThrow().username());
    }

    @Test
    void isEmptyWhenTheServiceAnswersNotFound() {
        respond(404);

        assertTrue(adapter.findById(5L).isEmpty());
    }

    @Test
    void failsWhenTheServiceIsUnavailable() {
        server.stop(0);

        assertThrows(ServiceUnavailableException.class, () -> adapter.findById(5L));
    }

    private void respond(int status) {
        server.createContext("/api/v1/users/5", exchange -> {
            byte[] body = "{\"id\":5,\"username\":\"ana\"}".getBytes();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }
}
