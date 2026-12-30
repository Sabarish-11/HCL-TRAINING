package com.hcl.assignment10.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentAndGradeControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void registersStudentAndReturnsDto() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Test Student","email":"test@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Test Student"));
    }

    @Test
    void rejectsInvalidStudentRequest() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"invalid"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.path").value("/api/students"));
    }

    @Test
    void calculatesWeightedGrade() throws Exception {
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Test Student","scores":[70,90,80],"strategy":"WEIGHTED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.strategy").value("WEIGHTED"))
                .andExpect(jsonPath("$.result").value(80.0))
                .andExpect(jsonPath("$.grade").value("DISTINCTION"));
    }
}
