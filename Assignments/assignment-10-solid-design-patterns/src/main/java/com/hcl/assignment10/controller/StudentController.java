package com.hcl.assignment10.controller;

import com.hcl.assignment10.dto.StudentRequest;
import com.hcl.assignment10.dto.StudentResponse;
import com.hcl.assignment10.service.StudentRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRegistrationService registrationService;

    public StudentController(StudentRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> register(
            @Valid @RequestBody StudentRequest request) {
        StudentResponse created = registrationService.register(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
