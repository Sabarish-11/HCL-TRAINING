package com.hcl.assignment01;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentFilterAppTest {

    @Test
    void shouldStoreAtLeastTenStudents() {
        assertTrue(StudentFilterApp.getStudents().size() >= 10);
    }

    @Test
    void shouldFilterStudentsScoringFiftyOrAbove() {
        List<Student> passed =
                StudentFilterApp.filterPassedStudents(
                        StudentFilterApp.getStudents());

        assertEquals(7, passed.size());
        assertTrue(passed.stream().allMatch(s -> s.marks() >= 50));
    }

    @Test
    void shouldIncludeStudentScoringExactlyFifty() {
        List<Student> passed =
                StudentFilterApp.filterPassedStudents(
                        StudentFilterApp.getStudents());

        assertTrue(passed.stream()
                .anyMatch(s -> s.studentId() == 110));
    }

    @Test
    void shouldConvertStudentIntoDisplayString() {
        Student student = new Student(101, "Arun", 85);

        String result = StudentFilterApp.formatStudent(student);

        assertEquals("ID: 101 | Name: Arun | Marks: 85", result);
    }

    @Test
    void shouldPrintOnlyPassedStudents() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output, true,
                    StandardCharsets.UTF_8));

            StudentFilterApp.printPassedStudents(
                    StudentFilterApp.getStudents());
        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("Arun"));
        assertTrue(result.contains("Kiran"));
        assertFalse(result.contains("Bala"));
        assertFalse(result.contains("Eswar"));
    }
}
