package com.staybits.gigmapapi.analytics.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.staybits.gigmapapi.analytics.infrastructure.persistence.jpa.repositories.AnalyticsEventRepository;
import com.staybits.gigmapapi.shared.infrastructure.security.JwtService;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

public class AnalyticsSteps {

    private static final String PATH = "/api/v1/analytics";
    private static final Long USER_ID = 1L;

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final JwtService jwtService;
    private final AnalyticsEventRepository analyticsEventRepository;

    private MockHttpServletResponse response;

    public AnalyticsSteps(MockMvc mockMvc, ObjectMapper objectMapper, JwtService jwtService,
                          AnalyticsEventRepository analyticsEventRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.jwtService = jwtService;
        this.analyticsEventRepository = analyticsEventRepository;
    }

    @Before
    public void reset() {
        analyticsEventRepository.deleteAll();
    }

    @Given("se registró el evento {string} con el detalle {string}")
    public void registered(String type, String metadata) throws Exception {
        register(type, metadata);
        status(201);
    }

    @When("se registra el evento {string} con el detalle {string}")
    public void register(String type, String metadata) throws Exception {
        send(HttpMethod.POST, PATH + "/events", Map.of("eventType", type, "userId", USER_ID, "metadata", metadata));
    }

    @When("se registra un evento sin usuario")
    public void registerWithoutUser() throws Exception {
        send(HttpMethod.POST, PATH + "/events", Map.of("eventType", "MAP_VIEWED"));
    }

    @When("se cuentan los eventos {string} del último día")
    public void countLastDay(String type) throws Exception {
        count(type, LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
    }

    @When("se cuentan los eventos {string} de la semana anterior")
    public void countLastWeek(String type) throws Exception {
        count(type, LocalDateTime.now().minusDays(14), LocalDateTime.now().minusDays(7));
    }

    @When("se cuentan los eventos {string} sin indicar el periodo")
    public void countWithoutWindow(String type) throws Exception {
        send(HttpMethod.GET, PATH + "/count?userId=1&eventType=" + type, null);
    }

    @When("se consultan los enlaces externos visitados")
    public void externalLinks() throws Exception {
        send(HttpMethod.GET, PATH + "/external-link-clicks?userId=1" + window(
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1)), null);
    }

    @When("un visitante sin token registra un evento")
    public void registerWithoutToken() throws Exception {
        response = mockMvc.perform(request(HttpMethod.POST, PATH + "/events")).andReturn().getResponse();
    }

    @Then("el sistema debe responder con el código {int}")
    public void status(int expected) {
        assertEquals(expected, response.getStatus());
    }

    @Then("el evento registrado debe ser {string}")
    public void eventType(String type) throws Exception {
        assertEquals(type, body().get("eventType").asText());
    }

    @Then("el total debe ser {int}")
    public void total(int expected) throws Exception {
        status(200);
        assertEquals(expected, body().asInt());
    }

    @Then("la lista debe contener solo {string}")
    public void onlyLink(String metadata) throws Exception {
        assertEquals(1, body().size());
        assertEquals(metadata, body().get(0).asText());
    }

    private void count(String type, LocalDateTime start, LocalDateTime end) throws Exception {
        send(HttpMethod.GET, PATH + "/count?userId=1&eventType=" + type + window(start, end), null);
    }

    private String window(LocalDateTime start, LocalDateTime end) {
        return "&start=" + start + "&end=" + end;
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
