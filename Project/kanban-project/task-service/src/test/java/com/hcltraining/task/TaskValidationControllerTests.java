package com.hcltraining.task;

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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "test-user", roles = "USER")
class TaskValidationControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void invalidCreateReturnsProblemDetailWithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/projects/101/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" ","description":"ok","priority":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'title')]" ).exists())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'priority')]" ).exists());
    }

    @Test
    void invalidFullReplacementReturns400FieldErrors() throws Exception {
        mockMvc.perform(put("/api/v1/tasks/987654")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" ","version":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'title')]" ).exists())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'description')]" ).exists())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'status')]" ).exists())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'priority')]" ).exists());
    }

    @Test
    void invalidPatchFieldReturns400() throws Exception {
        mockMvc.perform(patch("/api/v1/tasks/987654")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"   ","version":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'title')]" ).exists());
    }

    @Test
    void patchMustContainEditableFieldCustomRule() throws Exception {
        mockMvc.perform(patch("/api/v1/tasks/987654")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"version":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'request')]" ).exists());
    }

    @Test
    void validPartialPatchChangesOnlySuppliedFieldAndCustomRuleAcceptsIt() throws Exception {
        String created = mockMvc.perform(post("/api/v1/projects/901/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Keep existing title","description":"Keep description","priority":"HIGH"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(created.replaceAll("(?s).*\\\"id\\\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(patch("/api/v1/tasks/{taskId}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"priority":"MEDIUM","version":0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Keep existing title"))
                .andExpect(jsonPath("$.description").value("Keep description"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void missingTaskRemains404AndStaleVersionRemains409() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/987654"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));

        String created = mockMvc.perform(post("/api/v1/projects/902/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Versioned task","description":"Description","priority":"LOW"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(created.replaceAll("(?s).*\\\"id\\\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(patch("/api/v1/tasks/{taskId}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"HIGH\",\"version\":0}"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/tasks/{taskId}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"URGENT\",\"version\":0}"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409));
    }
}
