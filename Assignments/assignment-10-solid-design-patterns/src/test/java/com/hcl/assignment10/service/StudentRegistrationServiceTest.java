package com.hcl.assignment10.service;

import com.hcl.assignment10.dto.StudentRequest;
import com.hcl.assignment10.dto.StudentResponse;
import com.hcl.assignment10.model.Student;
import com.hcl.assignment10.notification.EmailSender;
import com.hcl.assignment10.repository.StudentRepository;
import com.hcl.assignment10.validation.StudentValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StudentRegistrationServiceTest {
    @Test
    void coordinatesValidatorRepositoryAndEmailSender() {
        StudentValidator validator = mock(StudentValidator.class);
        StudentRepository repository = mock(StudentRepository.class);
        EmailSender emailSender = mock(EmailSender.class);
        when(repository.save(any(Student.class)))
                .thenReturn(new Student(7L, "Test Student", "test@example.com"));

        StudentRegistrationService service =
                new StudentRegistrationService(validator, repository, emailSender);
        StudentResponse response =
                service.register(new StudentRequest("Test Student", "test@example.com"));

        assertEquals(7L, response.id());
        verify(validator).validate(any(StudentRequest.class));
        verify(repository).save(any(Student.class));
        verify(emailSender).sendRegistrationEmail("test@example.com", "Registration confirmed");
    }
}
