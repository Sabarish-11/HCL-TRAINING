package com.hcl.assignment09.service;

import com.hcl.assignment09.dto.StudentRequest;
import com.hcl.assignment09.dto.StudentResponse;
import com.hcl.assignment09.exception.StudentNotFoundException;
import com.hcl.assignment09.exception.StudentServiceException;
import com.hcl.assignment09.model.Student;
import com.hcl.assignment09.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private static final Logger LOG = LoggerFactory.getLogger(StudentService.class);
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public StudentResponse create(StudentRequest request) {
        LOG.info("Creating student");
        try {
            Student student = new Student(null, request.name().trim(), request.email());
            Student saved = studentRepository.save(student);
            LOG.info("Student created successfully with id={}", saved.id());
            return new StudentResponse(saved.id(), saved.name());
        } catch (RuntimeException exception) {
            LOG.error("Failed to create student", exception);
            throw new StudentServiceException("Student creation failed", exception);
        }
    }

    public StudentResponse findById(Long id) {
        try {
            Student student = studentRepository.findById(id)
                    .orElseThrow(() -> new StudentNotFoundException(id));
            LOG.info("Student lookup succeeded for id={}", id);
            return new StudentResponse(student.id(), student.name());
        } catch (StudentNotFoundException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            LOG.error("Failed to find student with id={}", id, exception);
            throw new StudentServiceException("Student lookup failed", exception);
        }
    }
}
