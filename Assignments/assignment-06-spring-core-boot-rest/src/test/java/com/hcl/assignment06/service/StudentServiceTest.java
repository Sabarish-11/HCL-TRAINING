package com.hcl.assignment06.service;

import com.hcl.assignment06.dto.StudentPatchRequest;
import com.hcl.assignment06.dto.StudentRequest;
import com.hcl.assignment06.dto.StudentResponse;
import com.hcl.assignment06.exception.DuplicateEmailException;
import com.hcl.assignment06.exception.StudentNotFoundException;
import com.hcl.assignment06.repository.InMemoryStudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(new InMemoryStudentRepository());
    }

    @Test
    void shouldCreateAndRetrieveStudent() {
        StudentResponse created = studentService.create(request(
                "Asha", "Nair", "asha@example.com", 20, "Computer Science"));

        assertEquals(1L, created.id());
        assertEquals(created, studentService.findById(created.id()));
        assertEquals(List.of(created), studentService.findAll());
    }

    @Test
    void shouldReplaceAndPatchStudentFields() {
        StudentResponse created = studentService.create(request(
                "Asha", "Nair", "asha@example.com", 20, "Computer Science"));

        StudentResponse replaced = studentService.replace(created.id(), request(
                "Asha", "Nair", "asha@example.com", 21, "Software Engineering"));
        assertEquals(21, replaced.age());
        assertEquals("Software Engineering", replaced.course());

        StudentResponse patched = studentService.patch(created.id(),
                new StudentPatchRequest("Ash", null, null, null, null));
        assertEquals("Ash", patched.firstName());
        assertEquals(21, patched.age());
    }

    @Test
    void shouldDeleteStudent() {
        StudentResponse created = studentService.create(request(
                "Asha", "Nair", "asha@example.com", 20, "Computer Science"));

        studentService.delete(created.id());

        assertTrue(studentService.findAll().isEmpty());
        assertThrows(StudentNotFoundException.class,
                () -> studentService.findById(created.id()));
    }

    @Test
    void shouldReportMissingStudent() {
        assertThrows(StudentNotFoundException.class, () -> studentService.findById(99L));
    }

    @Test
    void shouldRejectDuplicateEmailIgnoringCase() {
        studentService.create(request("Asha", "Nair", "asha@example.com", 20, "Computer Science"));

        assertThrows(DuplicateEmailException.class,
                () -> studentService.create(request("Ravi", "Kumar", "ASHA@example.com", 22, "Mathematics")));
    }

    @Test
    void shouldRejectEmptyPatch() {
        StudentResponse created = studentService.create(request(
                "Asha", "Nair", "asha@example.com", 20, "Computer Science"));

        assertThrows( com.hcl.assignment06.exception.InvalidStudentRequestException.class,
                () -> studentService.patch(created.id(), new StudentPatchRequest(null, null, null, null, null)));
    }

    private StudentRequest request(String firstName, String lastName, String email,
                                   Integer age, String course) {
        return new StudentRequest(firstName, lastName, email, age, course);
    }
}
