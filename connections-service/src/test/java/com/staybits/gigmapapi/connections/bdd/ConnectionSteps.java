package com.staybits.gigmapapi.connections.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRepository;
import com.staybits.gigmapapi.connections.infrastructure.persistence.jpa.repositories.ConnectionRequestRepository;
import com.staybits.gigmapapi.connections.support.UserReferences;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import com.staybits.gigmapapi.shared.infrastructure.security.JwtService;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.Mockito;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/**
 * Requests have the shape sent by the mobile app: without requesterId or userId
 * when creating, accepting or rejecting.
 */
public class ConnectionSteps {

    private static final String PATH = "/api/v1/connections";

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final JwtService jwtService;
    private final UsersContextFacade usersContextFacade;
    private final ConnectionRepository connectionRepository;
    private final ConnectionRequestRepository connectionRequestRepository;

    private final Map<String, UserReference> fans = new HashMap<>();
    private MockHttpServletResponse response;

    public ConnectionSteps(MockMvc mockMvc, ObjectMapper objectMapper, JwtService jwtService,
                           UsersContextFacade usersContextFacade, ConnectionRepository connectionRepository,
                           ConnectionRequestRepository connectionRequestRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.jwtService = jwtService;
        this.usersContextFacade = usersContextFacade;
        this.connectionRepository = connectionRepository;
        this.connectionRequestRepository = connectionRequestRepository;
    }

    @Before
    public void reset() {
        Mockito.reset(usersContextFacade);
        connectionRepository.deleteAll();
        connectionRequestRepository.deleteAll();
    }

    @Given("existen los fans {string} y {string}")
    public void fans(String first, String second) {
        fans.put(first, UserReferences.register(usersContextFacade, "FAN"));
        fans.put(second, UserReferences.register(usersContextFacade, "FAN"));
    }

    @Given("el servicio de usuarios no está disponible")
    public void usersServiceUnavailable() {
        Mockito.reset(usersContextFacade);
        when(usersContextFacade.findById(any()))
                .thenThrow(new ServiceUnavailableException("IAM service is unavailable", null));
        when(usersContextFacade.findByIds(any())).thenReturn(Map.of());
    }

    @When("{string} solicita conectar con {string}")
    public void requestConnection(String requester, String target) throws Exception {
        send(requester, HttpMethod.POST, "/requests", Map.of("targetId", id(target)));
    }

    @When("{string} acepta la solicitud")
    public void accept(String fan) throws Exception {
        send(fan, HttpMethod.PUT, "/requests/" + lastRequestId() + "/accept", null);
    }

    @When("{string} rechaza la solicitud")
    public void reject(String fan) throws Exception {
        send(fan, HttpMethod.DELETE, "/requests/" + lastRequestId() + "/reject", null);
    }

    @When("{string} consulta sus conexiones")
    public void getConnections(String fan) throws Exception {
        send(fan, HttpMethod.GET, "?userId=" + id(fan), null);
    }

    @When("{string} consulta las solicitudes recibidas sin indicar el usuario")
    public void getRequestsWithoutUser(String fan) throws Exception {
        send(fan, HttpMethod.GET, "/requests/incoming", null);
    }

    @When("un visitante sin token consulta las conexiones")
    public void getConnectionsWithoutToken() throws Exception {
        response = mockMvc.perform(request(HttpMethod.GET, PATH + "?userId=1")).andReturn().getResponse();
    }

    @Then("el sistema debe responder con el código {int}")
    public void status(int expected) {
        assertEquals(expected, response.getStatus());
    }

    @Then("{string} debe tener una solicitud enviada a {string}")
    public void hasOutgoing(String requester, String target) throws Exception {
        send(requester, HttpMethod.GET, "/requests/outgoing?userId=" + id(requester), null);
        assertEquals(1, body().size());
        assertEquals(id(target), body().get(0).get("targetId").asLong());
    }

    @Then("{string} debe tener una solicitud recibida de {string}")
    public void hasIncoming(String target, String requester) throws Exception {
        send(target, HttpMethod.GET, "/requests/incoming?userId=" + id(target), null);
        assertEquals(1, body().size());
        assertEquals(id(requester), body().get(0).get("requesterId").asLong());
    }

    @Then("{string} no debe tener solicitudes enviadas")
    public void hasNoOutgoing(String fan) throws Exception {
        send(fan, HttpMethod.GET, "/requests/outgoing?userId=" + id(fan), null);
        status(404);
    }

    @Then("{string} y {string} deben estar conectados")
    public void connected(String first, String second) throws Exception {
        assertTrue(areConnected(first, second));
    }

    @Then("{string} y {string} no deben estar conectados")
    public void notConnected(String first, String second) throws Exception {
        assertFalse(areConnected(first, second));
    }

    @Then("la conexión no debe incluir el nombre del usuario")
    public void withoutUsername() throws Exception {
        assertTrue(body().get(0).get("connectedUsername").isNull());
    }

    private boolean areConnected(String first, String second) throws Exception {
        send(first, HttpMethod.GET, "/check?userId1=" + id(first) + "&userId2=" + id(second), null);
        status(200);
        return body().asBoolean();
    }

    private Long lastRequestId() {
        return connectionRequestRepository.findAll().get(0).getId();
    }

    private Long id(String fan) {
        return fans.get(fan).id();
    }

    private void send(String fan, HttpMethod method, String path, Object payload) throws Exception {
        var user = fans.get(fan);
        var builder = request(method, PATH + path)
                .header("Authorization", "Bearer " + jwtService.generateToken(user.id(), user.email(), user.username()));
        if (payload != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(payload));
        }
        response = mockMvc.perform(builder).andReturn().getResponse();
    }

    private JsonNode body() throws Exception {
        return objectMapper.readTree(response.getContentAsString(StandardCharsets.UTF_8));
    }
}
