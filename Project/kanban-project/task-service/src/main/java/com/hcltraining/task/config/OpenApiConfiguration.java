package com.hcltraining.task.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springdoc.core.customizers.OpenApiCustomizer;
import java.util.List;
import java.util.Map;


@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenApiCustomizer documentUnexpectedErrors() {
        return api -> api.getPaths().values().forEach(path -> path.readOperations().forEach(operation -> {
            ApiResponses responses = operation.getResponses();
            if (responses == null) {
                return;
            }

            if (!responses.containsKey("500")) {
                responses.addApiResponse("500", new ApiResponse()
                        .description("Unexpected server error; generic ProblemDetail response"));
            }

            responses.forEach((status, response) -> {
                if (isErrorStatus(status)) {
                    documentProblemResponse(status, response);
                } else if (status.startsWith("2") && response.getContent() != null) {
                    MediaType json = response.getContent().get("application/json");
                    if (json == null && !response.getContent().isEmpty()) {
                        json = response.getContent().values().iterator().next();
                    }
                    if (json != null) {
                        response.setContent(new Content().addMediaType("application/json", json));
                    }
                }
            });
        }));
    }

    private boolean isErrorStatus(String status) {
        return status.startsWith("4") || status.startsWith("5");
    }

    private void documentProblemResponse(String status, ApiResponse response) {
        MediaType problemJson = response.getContent() == null
                ? null : response.getContent().get("application/problem+json");
        if (problemJson == null && response.getContent() != null && !response.getContent().isEmpty()) {
            problemJson = response.getContent().values().iterator().next();
        }
        if (problemJson == null) {
            problemJson = new MediaType();
        }
        problemJson.schema(new Schema<>().$ref("#/components/schemas/ProblemDetail"));

        if (status.equals("400")) {
            problemJson.addExamples("BadRequest", problemExample(
                    "Bad request", "The request contains invalid or malformed values.",
                    Map.of("type", "about:blank", "title", "Request validation failed",
                            "status", 400, "detail", "One or more request fields are invalid.",
                            "instance", "/api/v1/projects/101/tasks",
                            "fieldErrors", List.of(Map.of("field", "title",
                                    "message", "Task title is required")))));
        } else if (status.equals("409")) {
            problemJson.addExamples("Conflict", problemExample(
                    "Version conflict", "The supplied task version is stale.",
                    Map.of("type", "about:blank", "title", "Conflict", "status", 409,
                            "detail", "Task version conflict. Current version: 1",
                            "instance", "/api/v1/tasks/501")));
        } else if (status.equals("500")) {
            problemJson.addExamples("InternalServerError", problemExample(
                    "Unexpected server error", "An unexpected error occurred.",
                    Map.of("type", "about:blank", "title", "Internal Server Error",
                            "status", 500, "detail", "An unexpected error occurred.",
                            "instance", "/api/v1/tasks/501")));
        }

        response.setContent(new Content().addMediaType("application/problem+json", problemJson));
    }

    private Example problemExample(String summary, String description, Map<String, Object> value) {
        return new Example()
                .summary(summary)
                .description(description)
                .value(value);
    }

    @Bean
    OpenAPI taskServiceOpenApi() {
        OpenAPI api = new OpenAPI().info(new Info().title("Kanban Task Service API")
                .version("1.0.0")
                .description("Task management API with project-scoped routes, partial updates, version checks, validation ProblemDetail errors, and operational health endpoints."));
        api.path("/actuator/health", actuatorGet("Actuator health", "Spring Boot health indicator. Detailed components are hidden by the active application configuration.", Map.of("status", "UP")));
        api.path("/actuator/info", actuatorGet("Actuator info", "Spring Boot application information endpoint. The response may be empty when no info contributors are configured.", Map.of()));
        return api;
    }

    private PathItem actuatorGet(String summary, String description, Map<String, Object> example) {
        Schema<?> responseSchema = new Schema<>().type("object").additionalProperties(true);
        MediaType json = new MediaType().schema(responseSchema).addExamples("example", new Example().value(example));
        ApiResponse success = new ApiResponse().description("Endpoint response")
                .content(new Content().addMediaType("application/json", json));
        Operation operation = new Operation().summary(summary).description(description)
                .operationId(summary.toLowerCase().replace(' ', '-'))
                .responses(new ApiResponses().addApiResponse("200", success));
        return new PathItem().get(operation);
    }
}
