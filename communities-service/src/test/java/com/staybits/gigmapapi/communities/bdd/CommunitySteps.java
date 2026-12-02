package com.staybits.gigmapapi.communities.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.NotificationsContextFacade;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UserReference;
import com.staybits.gigmapapi.communities.application.internal.outboundservices.acl.UsersContextFacade;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Community;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Post;
import com.staybits.gigmapapi.communities.domain.model.aggregates.Thread;
import com.staybits.gigmapapi.communities.domain.model.commands.CreateCommunityCommand;
import com.staybits.gigmapapi.communities.domain.model.commands.CreatePostCommand;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommentRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.CommunityRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.PostRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.ReactionRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.ReportRepository;
import com.staybits.gigmapapi.communities.infrastructure.persistence.jpa.repositories.ThreadRepository;
import com.staybits.gigmapapi.communities.support.UserReferences;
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

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

public class CommunitySteps {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final JwtService jwtService;
    private final UsersContextFacade usersContextFacade;
    private final NotificationsContextFacade notificationsContextFacade;
    private final CommunityRepository communityRepository;
    private final PostRepository postRepository;
    private final ThreadRepository threadRepository;
    private final CommentRepository commentRepository;
    private final ReactionRepository reactionRepository;
    private final ReportRepository reportRepository;

    private UserReference user;
    private Community community;
    private Post post;
    private Thread thread;
    private MockHttpServletResponse response;

    public CommunitySteps(MockMvc mockMvc, ObjectMapper objectMapper, JwtService jwtService,
                          UsersContextFacade usersContextFacade,
                          NotificationsContextFacade notificationsContextFacade,
                          CommunityRepository communityRepository, PostRepository postRepository,
                          ThreadRepository threadRepository, CommentRepository commentRepository,
                          ReactionRepository reactionRepository, ReportRepository reportRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.jwtService = jwtService;
        this.usersContextFacade = usersContextFacade;
        this.notificationsContextFacade = notificationsContextFacade;
        this.communityRepository = communityRepository;
        this.postRepository = postRepository;
        this.threadRepository = threadRepository;
        this.commentRepository = commentRepository;
        this.reactionRepository = reactionRepository;
        this.reportRepository = reportRepository;
    }

    @Before
    public void reset() {
        Mockito.reset(usersContextFacade, notificationsContextFacade);
        reportRepository.deleteAll();
        reactionRepository.deleteAll();
        commentRepository.deleteAll();
        threadRepository.deleteAll();
        postRepository.deleteAll();
        communityRepository.deleteAll();
    }

    @Given("existe un usuario registrado en el sistema")
    public void aRegisteredUser() {
        user = UserReferences.register(usersContextFacade, "FAN");
    }

    @Given("existe una comunidad llamada {string}")
    public void aCommunity(String name) {
        community = communityRepository.save(new Community(new CreateCommunityCommand(name, "img", "Rock", "ROCK")));
    }

    @Given("el usuario aún no es miembro de esta comunidad")
    public void notAMember() throws Exception {
        assertFalse(members().toString().contains(user.id().toString()));
    }

    @Given("el usuario ya es miembro de esta comunidad")
    public void alreadyAMember() {
        community.getMembers().add(user.id());
        community = communityRepository.save(community);
    }

    @Given("otro usuario publicó en la comunidad")
    public void anotherUsersPost() {
        var author = UserReferences.register(usersContextFacade, "FAN");
        post = postRepository.save(new Post(new CreatePostCommand("Hola", "img", community.getId(), author.id()),
                community, author.id()));
    }

    @Given("existe un hilo en el foro")
    public void aThread() {
        thread = threadRepository.save(new Thread("Tema", "Contenido", "img", community, user.id()));
    }

    @Given("el servicio de usuarios no está disponible")
    public void usersServiceUnavailable() {
        Mockito.reset(usersContextFacade);
        when(usersContextFacade.findById(any()))
                .thenThrow(new ServiceUnavailableException("IAM service is unavailable", null));
        when(usersContextFacade.findByIds(any())).thenReturn(Map.of());
    }

    @Given("el servicio de notificaciones no está disponible")
    public void notificationsServiceUnavailable() {
        doThrow(new ServiceUnavailableException("Notifications service is unavailable", null))
                .when(notificationsContextFacade).notifyAllUsersOfNewPost(any(), any(), any(), any(), any());
    }

    @When("el usuario crea una comunidad con:")
    @When("el usuario intenta crear una comunidad con:")
    public void createCommunity(DataTable table) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        table.asMap().forEach((key, value) ->
                payload.put(key.equals("imageUrl") ? "image" : key, value == null ? "" : value));
        payload.put("genre", "ROCK");
        send(HttpMethod.POST, "/api/v1/communities", payload);
    }

    @When("el usuario se une a la comunidad")
    public void join() throws Exception {
        send(HttpMethod.POST, "/api/v1/communities/" + community.getId() + "/join?userId=" + user.id(), null);
    }

    @When("el usuario abandona la comunidad")
    public void leave() throws Exception {
        send(HttpMethod.DELETE, "/api/v1/communities/" + community.getId() + "/leave?userId=" + user.id(), null);
    }

    @When("el usuario publica {string} en la comunidad")
    public void publish(String content) throws Exception {
        send(HttpMethod.POST, "/api/v1/posts",
                Map.of("content", content, "imageUrl", "img", "communityId", community.getId(), "userId", user.id()));
    }

    @When("el usuario da like a la publicación")
    public void like() throws Exception {
        send(HttpMethod.POST, "/api/v1/posts/" + post.getId() + "/like?userId=" + user.id(), null);
    }

    @When("el usuario comenta {string} en el hilo")
    public void comment(String content) throws Exception {
        send(HttpMethod.POST, threadPath() + "/comments",
                Map.of("threadId", thread.getId(), "userId", user.id(), "content", content));
    }

    @When("el usuario consulta el hilo")
    public void getThread() throws Exception {
        send(HttpMethod.GET, threadPath(), null);
    }

    @When("el usuario reacciona al hilo con {string}")
    public void react(String emoji) throws Exception {
        send(HttpMethod.POST, threadPath() + "/reactions", Map.of("userId", user.id(), "emoji", emoji));
    }

    /** Same body as the mobile app: the thread is only in the path. */
    @When("el usuario reporta el hilo por {string}")
    public void report(String reason) throws Exception {
        send(HttpMethod.POST, threadPath() + "/reports", Map.of("reason", reason, "userId", user.id()));
    }

    @When("un visitante sin token consulta las comunidades")
    public void getCommunitiesWithoutToken() throws Exception {
        response = mockMvc.perform(request(HttpMethod.GET, "/api/v1/communities")).andReturn().getResponse();
    }

    @Then("el sistema debe crear la comunidad correctamente")
    public void communityCreated() {
        assertEquals(201, response.getStatus());
        assertEquals(1, communityRepository.count());
    }

    @Then("la comunidad debe tener nombre {string}")
    public void communityName(String name) throws Exception {
        assertEquals(name, body().get("name").asText());
    }

    @Then("la comunidad debe tener descripción {string}")
    public void communityDescription(String description) throws Exception {
        assertEquals(description, body().get("description").asText());
    }

    @Then("la comunidad debe tener una imagen {string}")
    public void communityImage(String image) throws Exception {
        assertEquals(image, body().get("image").asText());
    }

    @Then("el sistema debe rechazar la creación de la comunidad")
    public void communityRejected() {
        assertEquals(400, response.getStatus());
        assertEquals(0, communityRepository.count());
    }

    @Then("debe mostrarse un mensaje indicando datos inválidos")
    public void invalidData() throws Exception {
        assertTrue(body().get("message").asText().contains("cannot be null or blank"));
    }

    @Then("el usuario debe aparecer en la lista de miembros de la comunidad")
    public void isMember() throws Exception {
        assertEquals(200, response.getStatus());
        assertEquals(1, members().size());
        assertEquals(user.id(), members().get(0).asLong());
    }

    @Then("el usuario ya no debe aparecer en la lista de miembros de la comunidad")
    public void isNotMember() throws Exception {
        assertEquals(200, response.getStatus());
        assertEquals(0, members().size());
    }

    @Then("el sistema debe responder con el código {int}")
    public void status(int expected) {
        assertEquals(expected, response.getStatus());
    }

    @Then("se debe solicitar el aviso de la publicación con su id")
    public void newPostNotified() throws Exception {
        verify(notificationsContextFacade).notifyAllUsersOfNewPost(body().get("id").asLong(), "Hola a todos",
                community.getName(), user.username(), user.id());
    }

    @Then("la publicación debe quedar guardada")
    public void postStored() {
        assertEquals(1, postRepository.count());
    }

    @Then("la publicación debe incluir el like del usuario")
    public void postLiked() throws Exception {
        send(HttpMethod.GET, "/api/v1/posts/" + post.getId(), null);
        assertEquals(user.id(), body().get("likes").get(0).asLong());
    }

    @Then("se debe solicitar el aviso al autor")
    public void likeNotified() {
        verify(notificationsContextFacade).notifyUserOfPostLike(post.getUserId(), user.username(), post.getId());
    }

    @Then("el detalle del hilo debe incluir el comentario {string}")
    public void threadIncludesComment(String content) throws Exception {
        getThread();
        var comment = body().get("comments").get(0);
        assertEquals(content, comment.get("content").asText());
        assertEquals(user.username(), comment.get("userName").asText());
    }

    @Then("el comentario no debe incluir el nombre del autor")
    public void commentWithoutAuthor() throws Exception {
        assertTrue(body().get("comments").get(0).get("userName").isNull());
    }

    @Then("el reporte debe identificar el hilo y al usuario")
    public void reportIdentifiesThread() throws Exception {
        assertEquals(thread.getId(), body().get("threadId").asLong());
        assertEquals(user.id(), body().get("reporterId").asLong());
    }

    private String threadPath() {
        return "/api/v1/forums/threads/" + thread.getId();
    }

    private JsonNode members() throws Exception {
        var current = mockMvc.perform(request(HttpMethod.GET, "/api/v1/communities/" + community.getId())
                .header("Authorization", "Bearer " + token())).andReturn().getResponse();
        return objectMapper.readTree(current.getContentAsString(StandardCharsets.UTF_8)).get("members");
    }

    private void send(HttpMethod method, String path, Object payload) throws Exception {
        var builder = request(method, path).header("Authorization", "Bearer " + token());
        if (payload != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(payload));
        }
        response = mockMvc.perform(builder).andReturn().getResponse();
    }

    private String token() {
        return jwtService.generateToken(user.id(), user.email(), user.username());
    }

    private JsonNode body() throws Exception {
        return objectMapper.readTree(response.getContentAsString(StandardCharsets.UTF_8));
    }
}
