package com.hcltraining.task;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class TaskServiceDevProfileTests {

    @Autowired
    private MockMvc mockMvc;

    @Value("${server.port}")
    private int serverPort;

    @Test
    void shouldUseDevelopmentConfiguration() {
        assertEquals(8083, serverPort);
    }

    @Test
    void shouldReturnDevelopmentProfile() throws Exception {
        mockMvc.perform(get("/api/tasks/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeProfile").value("dev"));
    }

    @Test
    void shouldExposeHealthComponentDetails() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").exists());
    }
}