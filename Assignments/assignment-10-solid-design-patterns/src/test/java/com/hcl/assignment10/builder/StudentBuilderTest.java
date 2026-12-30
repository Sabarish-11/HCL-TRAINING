package com.hcl.assignment10.builder;

import com.hcl.assignment10.model.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StudentBuilderTest {
    @Test
    void builderCreatesStudentWithoutExposingEntityToController() {
        Student student = new StudentBuilder()
                .id(12L)
                .name("Test Student")
                .email("test@example.com")
                .build();

        assertEquals(12L, student.id());
        assertEquals("Test Student", student.name());
    }
}
