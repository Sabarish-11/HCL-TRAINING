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
@ActiveProfiles("prod")
class TaskServiceProdProfileTests {

    @Autowired
    private MockMvc mockMvc;

    @Value("${server.port}")
    private int serverPort;

    @Test
    void shouldUseProductionConfiguration() {
        assertEquals(8084, serverPort);
    }

    @Test
    void shouldReturnProductionProfile() throws Exception {
        mockMvc.perform(get("/api/tasks/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeProfile").value("prod"));
    }

    @Test
    void shouldHideHealthComponentDetails() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }
}