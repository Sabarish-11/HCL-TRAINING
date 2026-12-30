package com.hcl.assignment10.validation;

import com.hcl.assignment10.dto.StudentRequest;
import com.hcl.assignment10.exception.InvalidStudentException;
import org.springframework.stereotype.Component;

@Component
public class StudentValidator {
    public void validate(StudentRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidStudentException("Name is required");
        }
        if (request.email() == null || request.email().isBlank()) {
            throw new InvalidStudentException("Email is required");
        }
    }
}
