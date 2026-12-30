package com.hcl.assignment10.service;

import com.hcl.assignment10.dto.StudentRequest;

/**
 * Intentionally problematic SRP example. This class owns validation, persistence,
 * and email notification responsibilities even though they have unrelated reasons to change.
 */
public class ProblematicStudentService {
    public void register(StudentRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        System.out.println("INSERT INTO students(name, email) VALUES (?, ?)");
        System.out.println("Sending email to " + request.email());
    }
}
