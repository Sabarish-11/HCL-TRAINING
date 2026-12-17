package com.hcl.assignment06.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudentRequestValidationTest {

    private static Validator validator;
    private static AutoCloseable validatorFactory;

    @BeforeAll
    static void setUpValidator() {
        var factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        validatorFactory = factory::close;
    }

    @AfterAll
    static void closeValidator() throws Exception {
        validatorFactory.close();
    }

    @Test
    void shouldRejectBlankNamesInvalidEmailAndAgeOutsideRange() {
        StudentRequest request = new StudentRequest(" ", "", "not-an-email", 12, " ");

        var violations = validator.validate(request);

        assertEquals(5, violations.size());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("firstName")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("age")));
    }

    @Test
    void shouldRequireAge() {
        StudentRequest request = new StudentRequest("Asha", "Nair", "asha@example.com", null, "Computer Science");

        assertTrue(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("age")));
    }

    @Test
    void shouldRejectInvalidPatchValuesButAllowOmittedFields() {
        StudentPatchRequest invalidPatch = new StudentPatchRequest(null, null, "bad-email", 101, null);

        assertEquals(2, validator.validate(invalidPatch).size());
        assertTrue(validator.validate(new StudentPatchRequest("Asha", null, null, null, null)).isEmpty());
    }
}
