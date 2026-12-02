package com.staybits.gigmapapi.shared.infrastructure.documentation.openapi.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Documents the error responses that every service shares: protected operations
 * answer 403 without a valid token and errors do not return the resource.
 */
@Component
public class ErrorResponsesCustomizer implements OpenApiCustomizer {

    private static final List<String> PUBLIC_PATHS = List.of("/api/v1/auth/", "/api/v1/internal/");

    @Override
    public void customise(OpenAPI openApi) {
        if (openApi.getPaths() == null) {
            return;
        }
        openApi.getPaths().forEach((path, item) -> item.readOperations().forEach(operation -> {
            if (PUBLIC_PATHS.stream().anyMatch(path::startsWith)) {
                operation.setSecurity(List.of());
            } else {
                addForbidden(operation);
            }
            operation.getResponses().forEach((code, response) -> describeBody(path, code, response));
        }));
    }

    private void addForbidden(Operation operation) {
        if (!operation.getResponses().containsKey("403")) {
            operation.getResponses().addApiResponse("403",
                    new ApiResponse().description("Missing or invalid token"));
        }
    }

    private void describeBody(String path, String code, ApiResponse response) {
        switch (code) {
            case "403", "404" -> response.setContent(null);
            case "400" -> {
                // A response declared without content has no body.
                if (response.getContent() != null) {
                    response.setContent(errorContent(path, 400, "Bad Request", "Invalid request data"));
                }
            }
            case "401" -> response.setContent(json(Map.of("error", "Invalid credentials")));
            case "503" -> response.setContent(
                    errorContent(path, 503, "Service Unavailable", "IAM service is unavailable"));
            default -> { }
        }
    }

    private Content errorContent(String path, int status, String error, String message) {
        Map<String, Object> example = new LinkedHashMap<>();
        example.put("timestamp", "2026-12-02T18:16:42.388");
        example.put("status", status);
        example.put("error", error);
        example.put("message", message);
        example.put("path", path);
        return json(example);
    }

    private Content json(Object example) {
        return new Content().addMediaType("application/json", new MediaType().example(example));
    }
}
