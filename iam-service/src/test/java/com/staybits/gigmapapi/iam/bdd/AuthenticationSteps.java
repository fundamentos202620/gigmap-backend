package com.staybits.gigmapapi.iam.bdd;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.staybits.gigmapapi.iam.domain.model.aggregates.User;
import com.staybits.gigmapapi.iam.domain.model.valueobjects.Role;
import com.staybits.gigmapapi.iam.infrastructure.persistence.jpa.repositories.UserRepository;
import com.staybits.gigmapapi.shared.infrastructure.security.JwtService;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class AuthenticationSteps {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private MockHttpServletResponse response;
    private String submittedEmail;

    public AuthenticationSteps(MockMvc mockMvc, ObjectMapper objectMapper, UserRepository userRepository,
                               BCryptPasswordEncoder passwordEncoder, JwtService jwtService) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Before
    public void cleanUsers() {
        userRepository.deleteAll();
    }

    @Given("existe un usuario registrado con email {string} y contraseña {string}")
    public void aRegisteredUser(String email, String password) {
        userRepository.save(new User(email, "testuser", null, passwordEncoder.encode(password), Role.FAN));
    }

    @Given("ya existe un usuario con email {string}")
    public void aUserWithEmail(String email) {
        userRepository.save(new User(email, "existinguser", null, passwordEncoder.encode("password123"), Role.FAN));
    }

    @Given("ya existe un usuario con username {string}")
    public void aUserWithUsername(String username) {
        userRepository.save(new User("taken@example.com", username, null, passwordEncoder.encode("password123"), Role.FAN));
    }

    @When("el usuario envía las credenciales:")
    public void submitCredentials(DataTable table) throws Exception {
        send("/api/v1/auth/login", table);
    }

    @When("el visitante envía los datos de registro:")
    @When("el visitante intenta registrarse con:")
    @When("el visitante envía datos inválidos para registrarse:")
    public void submitRegistration(DataTable table) throws Exception {
        submittedEmail = table.asMap().get("email");
        send("/api/v1/auth/register", table);
    }

    @Then("el sistema debe autenticar al usuario correctamente")
    public void authenticated() {
        assertEquals(200, response.getStatus());
    }

    @Then("el sistema debe crear el usuario correctamente")
    public void created() {
        assertEquals(201, response.getStatus());
        assertTrue(userRepository.existsByEmail(submittedEmail));
    }

    @Then("debe devolver un token JWT válido")
    public void validToken() throws Exception {
        assertTrue(jwtService.validateToken(body().get("token").toString()));
    }

    @Then("debe responder con el mensaje {string}")
    public void message(String expected) throws Exception {
        assertEquals(expected, body().get("message"));
    }

    @Then("debe responder con el error {string}")
    public void error(String expected) throws Exception {
        assertEquals(expected, body().get("error"));
    }

    @Then("el sistema debe rechazar el inicio de sesión")
    public void loginRejected() {
        assertEquals(401, response.getStatus());
    }

    @Then("el sistema debe rechazar el registro")
    public void registrationRejected() {
        assertEquals(400, response.getStatus());
    }

    @Then("debe responder con un mensaje indicando que el username ya está en uso")
    public void usernameTaken() throws Exception {
        assertEquals("Username already taken", body().get("error"));
    }

    @Then("debe mostrar un mensaje indicando datos inválidos")
    public void invalidData() throws Exception {
        assertEquals("Invalid request data", body().get("message"));
    }

    private void send(String path, DataTable table) throws Exception {
        // Empty cells arrive as null and must reach the API as blank values.
        Map<String, String> payload = new HashMap<>();
        table.asMap().forEach((key, value) -> payload.put(key, value == null ? "" : value));
        response = mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andReturn().getResponse();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> body() throws Exception {
        return objectMapper.readValue(response.getContentAsString(StandardCharsets.UTF_8), Map.class);
    }
}
