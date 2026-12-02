package com.staybits.gigmapapi.relatedevents.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.ConcertsContextFacade;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.relatedevents.domain.model.aggregates.RelatedEvent;
import com.staybits.gigmapapi.relatedevents.domain.model.entities.Venue;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventStatus;
import com.staybits.gigmapapi.relatedevents.domain.model.valueobjects.EventType;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.RelatedEventRepository;
import com.staybits.gigmapapi.relatedevents.infrastructure.persistence.jpa.repositories.VenueRepository;
import com.staybits.gigmapapi.relatedevents.support.UserReferences;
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

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

public class RelatedEventSteps {

    private static final String PATH = "/api/v1/related-events";
    private static final Long CONCERT_ID = 7L;

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final JwtService jwtService;
    private final UsersContextFacade usersContextFacade;
    private final ConcertsContextFacade concertsContextFacade;
    private final RelatedEventRepository relatedEventRepository;
    private final VenueRepository venueRepository;

    private UserReference user;
    private Long eventId;
    private MockHttpServletResponse response;

    public RelatedEventSteps(MockMvc mockMvc, ObjectMapper objectMapper, JwtService jwtService,
                             UsersContextFacade usersContextFacade, ConcertsContextFacade concertsContextFacade,
                             RelatedEventRepository relatedEventRepository, VenueRepository venueRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.jwtService = jwtService;
        this.usersContextFacade = usersContextFacade;
        this.concertsContextFacade = concertsContextFacade;
        this.relatedEventRepository = relatedEventRepository;
        this.venueRepository = venueRepository;
    }

    @Before
    public void reset() {
        Mockito.reset(usersContextFacade, concertsContextFacade);
        relatedEventRepository.deleteAll();
        venueRepository.deleteAll();
    }

    @Given("un usuario autenticado y un concierto publicado")
    public void userAndConcert() {
        user = UserReferences.register(usersContextFacade, "FAN");
        when(concertsContextFacade.existsById(CONCERT_ID)).thenReturn(true);
    }

    @Given("el concierto tiene el evento {string}")
    public void concertHasEvent(String title) {
        saveEvent(title, LocalDateTime.now().plusDays(5).withNano(0));
    }

    @Given("el concierto tiene el evento ya iniciado {string}")
    public void concertHasStartedEvent(String title) {
        saveEvent(title, LocalDateTime.now().minusHours(1).withNano(0));
    }

    @Given("el usuario confirmó su asistencia")
    public void confirmed() throws Exception {
        confirm();
        status(200);
    }

    @Given("el servicio de conciertos no está disponible")
    public void concertsUnavailable() {
        when(concertsContextFacade.existsById(any()))
                .thenThrow(new ServiceUnavailableException("Concerts service is unavailable", null));
    }

    @Given("el servicio de usuarios no está disponible")
    public void usersUnavailable() {
        Mockito.reset(usersContextFacade);
        when(usersContextFacade.findById(any()))
                .thenThrow(new ServiceUnavailableException("IAM service is unavailable", null));
    }

    @When("crea el evento {string} para el concierto")
    public void create(String title) throws Exception {
        send(HttpMethod.POST, "", payload(title, CONCERT_ID, LocalDateTime.now().plusDays(3)));
    }

    @When("crea el evento {string} para un concierto inexistente")
    public void createForUnknownConcert(String title) throws Exception {
        send(HttpMethod.POST, "", payload(title, 999L, LocalDateTime.now().plusDays(3)));
    }

    @When("crea el evento {string} con una fecha pasada")
    public void createInThePast(String title) throws Exception {
        send(HttpMethod.POST, "", payload(title, CONCERT_ID, LocalDateTime.now().minusDays(1)));
    }

    @When("cambia su estado a {string} sin repetir el id en el cuerpo")
    public void changeStatus(String status) throws Exception {
        var event = relatedEventRepository.findById(eventId).orElseThrow();
        var payload = payload(event.getTitulo(), CONCERT_ID, event.getDatehour());
        payload.put("status", status);
        send(HttpMethod.PUT, "/" + eventId, payload);
    }

    @When("consulta los eventos del concierto")
    public void listByConcert() throws Exception {
        send(HttpMethod.GET, "/concert/" + CONCERT_ID, null);
    }

    @When("consulta todos los eventos relacionados")
    public void listAll() throws Exception {
        send(HttpMethod.GET, "", null);
    }

    @When("consulta el detalle del evento")
    public void detail() throws Exception {
        send(HttpMethod.GET, "/" + eventId, null);
    }

    @When("confirma su asistencia")
    public void confirm() throws Exception {
        send(HttpMethod.POST, "/participants", Map.of("relatedEventId", eventId, "userId", user.id()));
    }

    @When("confirma su asistencia a un evento inexistente")
    public void confirmUnknown() throws Exception {
        send(HttpMethod.POST, "/participants", Map.of("relatedEventId", 999, "userId", user.id()));
    }

    @When("cancela su asistencia")
    public void cancel() throws Exception {
        send(HttpMethod.DELETE, "/participants", Map.of("relatedEventId", eventId, "userId", user.id()));
    }

    @When("elimina el evento")
    public void delete() throws Exception {
        send(HttpMethod.DELETE, "/" + eventId, null);
    }

    @When("un visitante sin token consulta los eventos")
    public void listWithoutToken() throws Exception {
        response = mockMvc.perform(request(HttpMethod.GET, PATH)).andReturn().getResponse();
    }

    @Then("el sistema debe responder con el código {int}")
    public void status(int expected) {
        assertEquals(expected, response.getStatus());
    }

    @Then("el evento {string} debe aparecer en el concierto con fecha y lugar")
    public void visible(String title) throws Exception {
        listByConcert();
        status(200);
        contains(title);
    }

    @Then("la lista debe contener {string} con fecha y lugar")
    public void contains(String title) throws Exception {
        var event = body().get(0);
        assertEquals(title, event.get("titulo").asText());
        assertFalse(event.get("datehour").asText().isBlank());
        assertFalse(event.get("venue").get("address").asText().isBlank());
    }

    @Then("el detalle debe mostrar la ubicación, la fecha y la descripción")
    public void completeDetail() throws Exception {
        assertEquals("Av. Venezuela, Lima", body().get("venue").get("address").asText());
        assertFalse(body().get("datehour").asText().isBlank());
        assertEquals("Juntada de fans", body().get("descripcion").asText());
    }

    @Then("el usuario debe figurar como participante")
    public void isParticipant() throws Exception {
        detail();
        assertEquals(user.id(), body().get("participantes").get(0).asLong());
    }

    @Then("el evento no debe tener participantes")
    public void noParticipants() throws Exception {
        detail();
        assertTrue(body().get("participantes").isEmpty());
    }

    @Then("el estado del evento debe ser {string}")
    public void eventStatus(String status) throws Exception {
        detail();
        assertEquals(status, body().get("status").asText());
    }

    private void saveEvent(String title, LocalDateTime date) {
        var venue = venueRepository.save(new Venue("Estadio San Marcos", new BigDecimal("-12.05"),
                new BigDecimal("-77.08"), "Av. Venezuela, Lima", 32000));
        eventId = relatedEventRepository.save(new RelatedEvent(CONCERT_ID, title, date, "Juntada de fans",
                EventType.PREVIA, venue, EventStatus.PUBLICADO, user.id())).getId();
    }

    private Map<String, Object> payload(String title, Long concertId, LocalDateTime date) {
        var payload = new HashMap<String, Object>();
        payload.put("concertId", concertId);
        payload.put("titulo", title);
        payload.put("datehour", date.toString());
        payload.put("descripcion", "Juntada de fans");
        payload.put("tipo", "PREVIA");
        payload.put("venue", Map.of("name", "Estadio San Marcos", "address", "Av. Venezuela, Lima",
                "latitude", -12.05, "longitude", -77.08, "capacity", 32000));
        payload.put("status", "PUBLICADO");
        payload.put("organizadorId", user.id());
        return payload;
    }

    private void send(HttpMethod method, String path, Object payload) throws Exception {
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
