package com.hcltraining.task;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnTaskServiceHealth() throws Exception {
        mockMvc.perform(get("/api/tasks/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceName").value("task-service"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldReturnTaskServiceInfo() throws Exception {
        mockMvc.perform(get("/api/tasks/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceName").value("task-service"))
                .andExpect(jsonPath("$.activeProfile").value("default"));
    }
}