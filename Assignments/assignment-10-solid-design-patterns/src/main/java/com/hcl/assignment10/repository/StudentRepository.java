package com.hcl.assignment10.repository;

import com.hcl.assignment10.model.Student;

import java.util.Optional;

public interface StudentRepository {
    Student save(Student student);
    Optional<Student> findById(Long id);
}
