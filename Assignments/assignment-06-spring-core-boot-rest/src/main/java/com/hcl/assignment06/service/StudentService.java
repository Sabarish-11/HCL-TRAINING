package com.hcl.assignment06.service;

import com.hcl.assignment06.dto.StudentPatchRequest;
import com.hcl.assignment06.dto.StudentRequest;
import com.hcl.assignment06.dto.StudentResponse;
import com.hcl.assignment06.entity.Student;
import com.hcl.assignment06.exception.DuplicateEmailException;
import com.hcl.assignment06.exception.InvalidStudentRequestException;
import com.hcl.assignment06.exception.StudentNotFoundException;
import com.hcl.assignment06.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public StudentResponse findById(Long id) {
        return toResponse(getStudent(id));
    }

    public StudentResponse create(StudentRequest request) {
        ensureEmailAvailable(request.email(), null);
        Student student = new Student(null, request.firstName().trim(),
                request.lastName().trim(), request.email().trim(),
                request.age(), request.course().trim());
        return toResponse(studentRepository.save(student));
    }

    public StudentResponse replace(Long id, StudentRequest request) {
        Student student = getStudent(id);
        ensureEmailAvailable(request.email(), id);
        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setEmail(request.email().trim());
        student.setAge(request.age());
        student.setCourse(request.course().trim());
        return toResponse(studentRepository.save(student));
    }

    public StudentResponse patch(Long id, StudentPatchRequest request) {
        Student student = getStudent(id);
        if (request.firstName() == null && request.lastName() == null
                && request.email() == null && request.age() == null
                && request.course() == null) {
            throw new InvalidStudentRequestException("At least one field must be supplied");
        }
        if (request.email() != null) {
            ensureEmailAvailable(request.email(), id);
            student.setEmail(request.email().trim());
        }
        if (request.firstName() != null) student.setFirstName(request.firstName().trim());
        if (request.lastName() != null) student.setLastName(request.lastName().trim());
        if (request.age() != null) student.setAge(request.age());
        if (request.course() != null) student.setCourse(request.course().trim());
        return toResponse(studentRepository.save(student));
    }

    public void delete(Long id) {
        getStudent(id);
        studentRepository.deleteById(id);
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentStudentId) {
        studentRepository.findByEmail(email.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(currentStudentId)) {
                throw new DuplicateEmailException(email.trim());
            }
        });
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(student.getId(), student.getFirstName(),
                student.getLastName(), student.getEmail(), student.getAge(), student.getCourse());
    }
}
