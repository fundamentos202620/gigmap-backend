package com.staybits.gigmapapi.concerts.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.concerts.domain.model.aggregates.Concert;
import com.staybits.gigmapapi.concerts.domain.model.entities.Platform;
import com.staybits.gigmapapi.concerts.domain.model.entities.Venue;
import com.staybits.gigmapapi.concerts.domain.model.valueobjects.ConcertStatus;
import com.staybits.gigmapapi.concerts.domain.model.valueobjects.Genre;
import com.staybits.gigmapapi.concerts.infrastructure.persistence.jpa.repositories.ConcertRepository;
import com.staybits.gigmapapi.concerts.infrastructure.persistence.jpa.repositories.PlatformRepository;
import com.staybits.gigmapapi.concerts.infrastructure.persistence.jpa.repositories.VenueRepository;
import com.staybits.gigmapapi.concerts.support.UserReferences;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import com.staybits.gigmapapi.shared.infrastructure.security.JwtService;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.Mockito;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

public class ConcertSteps {

    private static final long UNKNOWN_USER_ID = 999999L;

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final JwtService jwtService;
    private final UsersContextFacade usersContextFacade;
    private final ConcertRepository concertRepository;
    private final VenueRepository venueRepository;
    private final PlatformRepository platformRepository;

    private UserReference user;
    private String venueName = "Estadio Nacional";
    private String platformName = "Teleticket";
    private Concert concert;
    private MockHttpServletResponse response;

    public ConcertSteps(MockMvc mockMvc, ObjectMapper objectMapper, JwtService jwtService,
                        UsersContextFacade usersContextFacade, ConcertRepository concertRepository,
                        VenueRepository venueRepository, PlatformRepository platformRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.jwtService = jwtService;
        this.usersContextFacade = usersContextFacade;
        this.concertRepository = concertRepository;
        this.venueRepository = venueRepository;
        this.platformRepository = platformRepository;
    }

    @Before
    public void reset() {
        Mockito.reset(usersContextFacade);
        concertRepository.deleteAll();
        venueRepository.deleteAll();
        platformRepository.deleteAll();
    }

    @Given("existe un artista con rol {string}")
    @Given("existe un usuario con rol {string}")
    public void aUserWithRole(String role) {
        user = UserReferences.register(usersContextFacade, role);
    }

    @Given("existe un venue válido llamado {string}")
    public void aVenue(String name) {
        venueName = name;
        venueRepository.save(new Venue(name, BigDecimal.TEN, BigDecimal.TEN, "Lima", 32000));
    }

    @Given("existe una plataforma válida llamada {string}")
    public void aPlatform(String name) {
        platformName = name;
        platformRepository.save(new Platform(name, "https://example.com/platform.png"));
    }

    @Given("existe un concierto publicado")
    public void aPublishedConcert() {
        var artist = UserReferences.register(usersContextFacade, "ARTIST");
        var venue = venueRepository.save(new Venue(venueName, BigDecimal.TEN, BigDecimal.TEN, "Lima", 32000));
        var platform = platformRepository.save(new Platform(platformName, "https://example.com/platform.png"));
        concert = concertRepository.save(new Concert("Rock Night", LocalDateTime.now().plusDays(10), "Rock", "img",
                venue, ConcertStatus.PUBLICADO, artist.id(), Genre.ROCK, platform));
    }

    @Given("el servicio de usuarios no está disponible")
    public void usersServiceUnavailable() {
        Mockito.reset(usersContextFacade);
        when(usersContextFacade.findById(any()))
                .thenThrow(new ServiceUnavailableException("IAM service is unavailable", null));
        when(usersContextFacade.findByIds(any())).thenReturn(Map.of());
    }

    @When("el artista crea un concierto con:")
    public void createConcert(DataTable table) throws Exception {
        create(table.asMap());
    }

    @When("intenta crear un concierto")
    public void createValidConcert() throws Exception {
        create(Map.of("title", "Rock Night", "description", "Rock", "date", "2030-11-29T20:00:00",
                "imageUrl", "img", "status", "PUBLICADO", "genre", "ROCK"));
    }

    @When("el artista intenta crear un concierto con campos vacíos")
    public void createEmptyConcert() throws Exception {
        create(Map.of("title", "", "description", "", "date", "", "imageUrl", "", "status", "", "genre", ""));
    }

    @When("el usuario confirma su asistencia al concierto")
    public void confirmAttendance() throws Exception {
        sendAttendee(HttpMethod.POST, user.id());
    }

    @When("el usuario cancela su asistencia al concierto")
    public void cancelAttendance() throws Exception {
        sendAttendee(HttpMethod.DELETE, user.id());
    }

    @When("un usuario inexistente confirma su asistencia al concierto")
    public void unknownUserConfirmsAttendance() throws Exception {
        sendAttendee(HttpMethod.POST, UNKNOWN_USER_ID);
    }

    @When("el usuario consulta el concierto")
    public void getConcert() throws Exception {
        send(HttpMethod.GET, "/api/v1/concerts/" + concert.getId(), null);
    }

    @When("un visitante sin token consulta el concierto")
    public void getConcertWithoutToken() throws Exception {
        response = mockMvc.perform(request(HttpMethod.GET, "/api/v1/concerts/" + concert.getId()))
                .andReturn().getResponse();
    }

    @Then("el sistema debe crear el concierto correctamente")
    public void concertCreated() {
        assertEquals(201, response.getStatus());
        assertEquals(1, concertRepository.count());
    }

    @Then("el concierto debe tener título {string}")
    public void concertTitle(String title) throws Exception {
        assertEquals(title, body().get("name").asText());
    }

    @Then("el concierto debe tener género {string}")
    public void concertGenre(String genre) throws Exception {
        assertEquals(genre, body().get("genre").asText());
    }

    @Then("el concierto debe tener estado {string}")
    public void concertStatus(String status) throws Exception {
        assertEquals(status, body().get("status").asText());
    }

    @Then("el sistema debe rechazar la operación")
    @Then("el sistema debe rechazar el concierto")
    public void concertRejected() {
        assertEquals(400, response.getStatus());
        assertEquals(0, concertRepository.count());
    }

    @Then("se debe indicar que el usuario no es un artista válido")
    public void notAnArtist() throws Exception {
        assertTrue(body().get("message").asText().contains("ARTIST role"));
    }

    @Then("debe mostrar un mensaje indicando datos inválidos")
    public void invalidData() throws Exception {
        assertTrue(body().get("message").asText().contains("cannot be null or blank"));
    }

    @Then("el sistema debe responder con el código {int}")
    public void status(int expected) {
        assertEquals(expected, response.getStatus());
    }

    @Then("el usuario debe figurar entre los asistentes")
    public void attending() throws Exception {
        assertEquals(1, body().get("attendees").size());
        assertEquals(user.id(), body().get("attendees").get(0).asLong());
    }

    @Then("el usuario no debe figurar entre los asistentes")
    public void notAttending() throws Exception {
        assertEquals(0, body().get("attendees").size());
    }

    @Then("el concierto no debe incluir los datos del artista")
    public void withoutArtist() throws Exception {
        assertTrue(body().get("artist").isNull());
    }

    private void create(Map<String, String> fields) throws Exception {
        Map<String, Object> payload = new HashMap<>(fields);
        payload.put("userId", user.id());
        payload.put("venue", Map.of("name", venueName, "address", "Lima", "latitude", 10, "longitude", 10,
                "capacity", 32000));
        payload.put("platform", Map.of("platformName", platformName, "platformImage", "img"));
        send(HttpMethod.POST, "/api/v1/concerts", payload);
    }

    private void sendAttendee(HttpMethod method, Long userId) throws Exception {
        send(method, "/api/v1/concerts/attendees", Map.of("concertId", concert.getId(), "userId", userId));
    }

    private void send(HttpMethod method, String path, Object payload) throws Exception {
        var builder = request(method, path)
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
