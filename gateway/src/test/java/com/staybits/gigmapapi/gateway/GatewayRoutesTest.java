package com.staybits.gigmapapi.gateway;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Each service is replaced by a server that answers with its own name.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutesTest {

    private static final List<String> SERVICES = List.of("iam", "concerts", "communities", "connections",
            "relatedevents", "analytics", "notifications");
    private static final List<HttpServer> SERVERS = new ArrayList<>();

    @Autowired
    private TestRestTemplate restTemplate;

    @DynamicPropertySource
    static void services(DynamicPropertyRegistry registry) throws IOException {
        for (String service : SERVICES) {
            String url = start(service);
            registry.add(service.toUpperCase() + "_SERVICE_URL", () -> url);
        }
    }

    @AfterAll
    static void stop() {
        SERVERS.forEach(server -> server.stop(0));
    }

    @ParameterizedTest
    @CsvSource({
            "/api/v1/auth/login, iam",
            "/api/v1/users, iam",
            "/api/v1/users/1, iam",
            "/api/v1/artists/1/stats, iam",
            "/api/v1/concerts, concerts",
            "/api/v1/concerts/1/attendees, concerts",
            "/api/v1/communities, communities",
            "/api/v1/forums/1/threads, communities",
            "/api/v1/posts/1, communities",
            "/api/v1/connections/requests, connections",
            "/api/v1/related-events, relatedevents",
            "/api/v1/related-events/concert/1, relatedevents",
            "/api/v1/analytics/count, analytics",
            "/api/v1/notifications/user/1, notifications",
            "/api/v1/device_tokens, notifications"
    })
    void sendsEachPathToItsService(String path, String service) {
        var response = restTemplate.getForEntity(path, String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(service, response.getBody());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/internal/notifications/new-post", "/api/v1/unknown", "/api/v1"})
    void doesNotPublishOtherPaths(String path) {
        assertEquals(HttpStatus.NOT_FOUND, restTemplate.getForEntity(path, String.class).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, restTemplate.postForEntity(path, null, String.class).getStatusCode());
    }

    @Test
    void forwardsTheToken() {
        var headers = new HttpHeaders();
        headers.setBearerAuth("token");

        var response = restTemplate.exchange("/api/v1/concerts", HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertEquals("Bearer token", response.getHeaders().getFirst("X-Received-Authorization"));
    }

    @Test
    @Order(Integer.MAX_VALUE)
    void answersUnavailableWhenTheServiceIsDown() {
        SERVERS.get(SERVICES.indexOf("notifications")).stop(0);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE,
                restTemplate.getForEntity("/api/v1/notifications/user/1", String.class).getStatusCode());
    }

    private static String start(String service) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            byte[] body = service.getBytes();
            String token = exchange.getRequestHeaders().getFirst("Authorization");
            if (token != null) {
                exchange.getResponseHeaders().add("X-Received-Authorization", token);
            }
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        SERVERS.add(server);
        return "http://localhost:" + server.getAddress().getPort();
    }
}
