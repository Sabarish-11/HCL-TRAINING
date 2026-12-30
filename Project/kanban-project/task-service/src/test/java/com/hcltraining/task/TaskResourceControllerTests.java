
package com.hcltraining.task;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "test-user", roles = "USER")
class TaskResourceControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void swaggerUiIsAvailableAndOpenApiIsGenerated() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.paths").isMap());
    }

    @Test
    void openApiDocumentsStatusSpecificProblemExamplesAndMediaTypes() throws Exception {
        String openApiJson = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode openApi = objectMapper.readTree(openApiJson);
        JsonNode responses = openApi.path("paths");

        assertProblemExample(responses, "/api/v1/projects/{projectId}/tasks",
                "post", "400", "BadRequest", 400);
        assertProblemExample(responses, "/api/v1/tasks/{taskId}",
                "put", "409", "Conflict", 409);
        assertProblemExample(responses, "/api/v1/tasks/{taskId}",
                "put", "500", "InternalServerError", 500);

        assertFalse(openApi.path("components").path("schemas").path("ProblemDetail")
                .has("example"), "The shared ProblemDetail schema must not contain a status-specific example");

        responses.properties().forEach(path -> path.getValue().properties().forEach(method -> {
            JsonNode operationResponses = method.getValue().path("responses");
            operationResponses.properties().forEach(response -> {
                String code = response.getKey();
                JsonNode content = response.getValue().path("content");
                if (code.startsWith("4") || code.startsWith("5")) {
                    assertTrue(content.has("application/problem+json"),
                            code + " responses must use application/problem+json");
                    assertEquals(1, content.size(), code + " responses must not advertise another media type");
                } else if (code.startsWith("2") && !content.isMissingNode() && !content.isEmpty()) {
                    assertTrue(content.has("application/json"),
                            code + " JSON responses must use application/json");
                    assertEquals(1, content.size(), code + " responses must not advertise another media type");
                }
            });
        }));
    }

    private void assertProblemExample(JsonNode paths, String path, String method,
                                      String status, String exampleName, int expectedStatus) {
        JsonNode example = paths.path(path).path(method).path("responses").path(status)
                .path("content").path("application/problem+json").path("examples").path(exampleName);
        assertEquals(expectedStatus, example.path("value").path("status").asInt());
        assertFalse(example.path("description").asText().isBlank());
    }

    @Test
    void putWithUnchangedValuesStillIncrementsVersion() throws Exception {
        long taskId = createTask("Unchanged PUT", "Same description", "MEDIUM");

        mockMvc.perform(put("/api/v1/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Unchanged PUT","description":"Same description",
                                 "status":"TODO","priority":"MEDIUM","version":0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void patchWithUnchangedValuesStillIncrementsVersion() throws Exception {
        long taskId = createTask("Unchanged PATCH", "Same description", "HIGH");

        mockMvc.perform(patch("/api/v1/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"priority":"HIGH","version":0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));
    }

    private long createTask(String title, String description, String priority) throws Exception {
        String response = mockMvc.perform(post("/api/v1/projects/101/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"%s","description":"%s","priority":"%s"}
                                """.formatted(title, description, priority)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(response.replaceAll("(?s).*\\\"id\\\"\\s*:\\s*(\\d+).*", "$1"));
    }

    @Test
    @WithMockUser(username = "test-admin", roles = "ADMIN")
    void shouldCompleteTaskCrudAndUpdateWorkflow() throws Exception {
        String createRequest = """
                {
                    "title": "Design login page",
                    "description": "Create login UI",
                    "priority": "HIGH"
                }
                """;

        String createdResponse = mockMvc.perform(post("/api/v1/projects/101/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.projectId").value(101))
                .andExpect(jsonPath("$.title").value("Design login page"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.version").value(0))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long taskId = Long.parseLong(
                createdResponse.replaceAll("(?s).*\"id\"\\s*:\\s*(\\d+).*", "$1")
        );

        mockMvc.perform(get("/api/v1/projects/101/tasks")
                        .param("status", "TODO")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(taskId));

        // Nested resource retrieval.
        mockMvc.perform(get(
                        "/api/v1/projects/101/tasks/{taskId}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.projectId").value(101))
                .andExpect(jsonPath("$.title").value("Design login page"));

        // A task must not be accessible through a different project.
        mockMvc.perform(get(
                        "/api/v1/projects/202/tasks/{taskId}", taskId))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/tasks/{taskId}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Design login page"));

        String replaceRequest = """
                {
                    "title": "Design updated login page",
                    "description": "Create responsive login UI",
                    "status": "IN_PROGRESS",
                    "priority": "URGENT",
                    "version": 0
                }
                """;

        mockMvc.perform(put("/api/v1/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replaceRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Design updated login page"))
                .andExpect(jsonPath("$.description").value("Create responsive login UI"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.priority").value("URGENT"))
                .andExpect(jsonPath("$.version").value(1));

        // PATCH changes priority only; other fields must remain unchanged.
        String patchRequest = """
                {
                    "priority": "MEDIUM",
                    "version": 1
                }
                """;

        mockMvc.perform(patch("/api/v1/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Design updated login page"))
                .andExpect(jsonPath("$.description").value("Create responsive login UI"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.version").value(2));

        String statusRequest = """
                {
                    "status": "IN_REVIEW",
                    "version": 2
                }
                """;

        mockMvc.perform(patch("/api/v1/tasks/{taskId}/status", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_REVIEW"))
                .andExpect(jsonPath("$.version").value(3));

        String assigneeRequest = """
                {
                    "assigneeId": 5,
                    "version": 3
                }
                """;

        mockMvc.perform(patch("/api/v1/tasks/{taskId}/assignee", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assigneeRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assigneeId").value(5))
                .andExpect(jsonPath("$.version").value(4));

        String staleVersionRequest = """
                {
                    "priority": "HIGH",
                    "version": 3
                }
                """;

        mockMvc.perform(patch("/api/v1/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staleVersionRequest))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/tasks/{taskId}", taskId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/tasks/{taskId}", taskId))
                .andExpect(status().isNotFound());

        mockMvc.perform(get(
                        "/api/v1/projects/101/tasks/{taskId}", taskId))
                .andExpect(status().isNotFound());
    }
}
