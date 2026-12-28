package com.hcl.assignment08.service;

import com.hcl.assignment08.dto.StudentRequest;
import com.hcl.assignment08.dto.StudentResponse;
import com.hcl.assignment08.exception.StudentNotFoundException;
import com.hcl.assignment08.model.Student;
import com.hcl.assignment08.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeCalculator gradeCalculator;

    public StudentService(StudentRepository studentRepository, GradeCalculator gradeCalculator) {
        this.studentRepository = studentRepository;
        this.gradeCalculator = gradeCalculator;
    }

    public StudentResponse create(StudentRequest request) {
        Student student = new Student(null, request.name().trim(), request.marks(),
                gradeCalculator.calculateGrade(request.marks()));
        return toResponse(studentRepository.save(student));
    }

    public StudentResponse findById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return toResponse(student);
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(student.id(), student.name(), student.marks(), student.grade());
    }
}
