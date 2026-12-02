package com.staybits.gigmapapi.communities.core.integration.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void documentsEveryOperationWithDescriptionAndErrors() throws Exception {
        JsonNode paths = objectMapper.readTree(mockMvc.perform(get("/v3/api-docs"))
                .andReturn().getResponse().getContentAsString()).get("paths");
        int operations = 0;

        for (var path : paths.properties()) {
            for (var operation : path.getValue().properties()) {
                operations++;
                String name = operation.getKey() + " " + path.getKey();
                assertFalse(operation.getValue().path("description").asText().isBlank(), name);
                boolean isPublic = path.getKey().startsWith("/api/v1/auth/");
                assertEquals(!isPublic, operation.getValue().get("responses").has("403"), name);
            }
        }

        assertEquals(28, operations);
    }

    @Test
    void documentsUnavailableServices() throws Exception {
        JsonNode paths = objectMapper.readTree(mockMvc.perform(get("/v3/api-docs"))
                .andReturn().getResponse().getContentAsString()).get("paths");

        assertTrue(paths.get("/api/v1/posts").get("post").get("responses").has("503"));
        assertTrue(paths.get("/api/v1/communities/{communityId}/join").get("post").get("responses").has("503"));
        assertTrue(paths.get("/api/v1/forums/{forumId}/threads").get("post").get("responses").has("503"));
    }
}
