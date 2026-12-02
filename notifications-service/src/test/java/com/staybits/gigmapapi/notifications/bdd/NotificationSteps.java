package com.staybits.gigmapapi.notifications.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.staybits.gigmapapi.notifications.application.internal.outboundservices.CloudMessagingService;
import com.staybits.gigmapapi.notifications.infrastructure.persistence.jpa.repositories.DeviceTokenRepository;
import com.staybits.gigmapapi.notifications.infrastructure.persistence.jpa.repositories.NotificationRepository;
import com.staybits.gigmapapi.shared.infrastructure.security.JwtService;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.mockito.Mockito;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

public class NotificationSteps {

    private static final Long USER_ID = 1L;
    private static final Map<String, Long> USERS = Map.of("Ana", USER_ID, "Luis", 2L);

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final JwtService jwtService;
    private final CloudMessagingService cloudMessagingService;
    private final DeviceTokenRepository deviceTokenRepository;
    private final NotificationRepository notificationRepository;

    private MockHttpServletResponse response;

    public NotificationSteps(MockMvc mockMvc, ObjectMapper objectMapper, JwtService jwtService,
                             CloudMessagingService cloudMessagingService, DeviceTokenRepository deviceTokenRepository,
                             NotificationRepository notificationRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.jwtService = jwtService;
        this.cloudMessagingService = cloudMessagingService;
        this.deviceTokenRepository = deviceTokenRepository;
        this.notificationRepository = notificationRepository;
    }

    @Before
    public void reset() {
        Mockito.reset(cloudMessagingService);
        notificationRepository.deleteAll();
        deviceTokenRepository.deleteAll();
    }

    @Given("{string} registró el dispositivo {string}")
    public void registered(String user, String token) throws Exception {
        registerDevice(user, token);
        status(201);
    }

    @When("{string} registra el dispositivo {string}")
    public void registerDevice(String user, String token) throws Exception {
        send(HttpMethod.POST, "/api/v1/device_tokens", Map.of("userId", USERS.get(user), "token", token));
    }

    @When("se registra un dispositivo sin usuario")
    public void registerWithoutUser() throws Exception {
        send(HttpMethod.POST, "/api/v1/device_tokens", Map.of("token", "x"));
    }

    @When("{string} da like a una publicación de {string}")
    public void like(String liker, String author) throws Exception {
        internal("post-like", Map.of("authorId", USERS.get(author), "likerUsername", liker, "postId", 5));
    }

    @When("{string} publica {string} en la comunidad {string}")
    public void newPost(String author, String content, String community) throws Exception {
        internal("new-post", Map.of("postId", 5, "postContent", content, "communityName", community,
                "username", author, "userId", USERS.get(author)));
    }

    @When("se envía a {string} el recordatorio del concierto {string}")
    public void reminder(String user, String concert) throws Exception {
        internal("concert-reminder", Map.of("userId", USERS.get(user), "concertId", 7, "concertTitle", concert,
                "venueName", "San Marcos", "dateTime", "2027-01-15T20:00:00"));
    }

    @When("se envía una notificación al dispositivo {string}")
    public void push(String token) throws Exception {
        send(HttpMethod.POST, "/api/v1/notifications?token=" + token + "&title=Hola&body=Mensaje", null);
    }

    @When("{string} consulta sus notificaciones")
    public void list(String user) throws Exception {
        send(HttpMethod.GET, "/api/v1/notifications/user/" + USERS.get(user), null);
    }

    @When("un visitante sin token consulta las notificaciones")
    public void listWithoutToken() throws Exception {
        response = mockMvc.perform(request(HttpMethod.GET, "/api/v1/notifications/user/1")).andReturn().getResponse();
    }

    @Then("el sistema debe responder con el código {int}")
    public void status(int expected) {
        assertEquals(expected, response.getStatus());
    }

    @Then("{string} debe tener {int} notificación con el título {string}")
    public void hasNotification(String user, int count, String title) throws Exception {
        list(user);
        status(200);
        assertEquals(count, body().size());
        assertEquals(title, body().get(0).get("title").asText());
    }

    @Then("{string} no debe tener notificaciones")
    public void hasNone(String user) throws Exception {
        list(user);
        status(404);
    }

    @Then("el dispositivo {string} debe recibir {int} aviso")
    public void received(String token, int count) {
        verify(cloudMessagingService, times(count)).sendNotification(eq(token), anyString(), anyString());
    }

    private void internal(String path, Object payload) throws Exception {
        response = mockMvc.perform(request(HttpMethod.POST, "/api/v1/internal/notifications/" + path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload))).andReturn().getResponse();
        status(202);
    }

    private void send(HttpMethod method, String path, Object payload) throws Exception {
        var builder = request(method, path)
                .header("Authorization", "Bearer " + jwtService.generateToken(USER_ID, "ana@example.com", "ana"));
        if (payload != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(payload));
        }
        response = mockMvc.perform(builder).andReturn().getResponse();
    }

    private JsonNode body() throws Exception {
        return objectMapper.readTree(response.getContentAsString(StandardCharsets.UTF_8));
    }
}
