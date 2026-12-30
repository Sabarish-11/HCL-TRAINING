package com.hcl.assignment10.service;

import com.hcl.assignment10.dto.StudentRequest;
import com.hcl.assignment10.dto.StudentResponse;
import com.hcl.assignment10.model.Student;
import com.hcl.assignment10.notification.EmailSender;
import com.hcl.assignment10.repository.StudentRepository;
import com.hcl.assignment10.validation.StudentValidator;
import org.springframework.stereotype.Service;

@Service
public class StudentRegistrationService {
    private final StudentValidator validator;
    private final StudentRepository repository;
    private final EmailSender emailSender;

    public StudentRegistrationService(
            StudentValidator validator,
            StudentRepository repository,
            EmailSender emailSender) {
        this.validator = validator;
        this.repository = repository;
        this.emailSender = emailSender;
    }

    public StudentResponse register(StudentRequest request) {
        validator.validate(request);
        Student saved = repository.save(new Student(null, request.name().trim(), request.email()));
        emailSender.sendRegistrationEmail(saved.email(), "Registration confirmed");
        return new StudentResponse(saved.id(), saved.name());
    }
}
