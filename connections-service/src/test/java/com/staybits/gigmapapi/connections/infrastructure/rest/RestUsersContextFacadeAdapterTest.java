package com.staybits.gigmapapi.connections.infrastructure.rest;

import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RestUsersContextFacadeAdapterTest {

    private static final String USER = "{\"id\":7,\"username\":\"luna\",\"role\":\"ARTIST\",\"unknownField\":true}";

    private final AtomicReference<String> requestedUri = new AtomicReference<>();
    private final AtomicReference<String> authorization = new AtomicReference<>();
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
        RequestContextHolder.resetRequestAttributes();
        server.stop(0);
    }

    @Test
    void findByIdMapsTheUser() {
        respond(200, USER);

        var user = adapter.findById(7L);

        assertTrue(user.isPresent());
        assertEquals("luna", user.get().username());
        assertTrue(user.get().hasArtistRole());
    }

    @Test
    void findByIdReturnsEmptyWhenTheUserDoesNotExist() {
        respond(404, "");

        assertTrue(adapter.findById(7L).isEmpty());
    }

    @Test
    void findByIdFailsWhenIamIsUnavailable() {
        server.stop(0);

        assertThrows(ServiceUnavailableException.class, () -> adapter.findById(7L));
    }

    @Test
    void findByIdsRequestsEachIdOnceAndForwardsTheToken() {
        respond(200, "[" + USER + "]");
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        var users = adapter.findByIds(List.of(7L, 7L, 3L));

        assertEquals("/api/v1/users?ids=3&ids=7", requestedUri.get());
        assertEquals("Bearer token", authorization.get());
        assertEquals("luna", users.get(7L).username());
    }

    @Test
    void findByIdsReturnsNoUsersWhenIamIsUnavailable() {
        server.stop(0);

        assertTrue(adapter.findByIds(List.of(7L)).isEmpty());
    }

    private void respond(int status, String body) {
        server.createContext("/", exchange -> {
            requestedUri.set(exchange.getRequestURI().toString());
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
    }
}
