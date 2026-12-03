package com.staybits.gigmapapi.relatedevents.infrastructure.rest;

import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;

import static org.junit.jupiter.api.Assertions.*;

class RestConcertsContextFacadeAdapterTest {

    private HttpServer server;
    private RestConcertsContextFacadeAdapter adapter;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.start();
        adapter = new RestConcertsContextFacadeAdapter("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void existsWhenTheServiceFindsTheConcert() {
        respond(200);

        assertTrue(adapter.existsById(5L));
    }

    @Test
    void doesNotExistWhenTheServiceAnswersNotFound() {
        respond(404);

        assertFalse(adapter.existsById(5L));
    }

    @Test
    void failsWhenTheServiceIsUnavailable() {
        server.stop(0);

        assertThrows(ServiceUnavailableException.class, () -> adapter.existsById(5L));
    }

    private void respond(int status) {
        server.createContext("/api/v1/concerts/5", exchange -> {
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
        });
    }
}
