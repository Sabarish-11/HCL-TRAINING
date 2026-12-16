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
import java.util.Map;


@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenApiCustomizer documentUnexpectedErrors() {
        return api -> api.getPaths().values().forEach(path -> path.readOperations().forEach(operation -> {
            if (operation.getResponses() != null && !operation.getResponses().containsKey("500")) {
                Schema<?> problem = new Schema<>().$ref("#/components/schemas/ProblemDetail");
                Content content = new Content().addMediaType("application/problem+json", new MediaType().schema(problem));
                operation.getResponses().addApiResponse("500", new ApiResponse().description("Unexpected server error; generic ProblemDetail response").content(content));
            }
        }));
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
