package com.hcl.assignment09.repository;

import com.hcl.assignment09.model.Student;

import java.util.Optional;

public interface StudentRepository {
    Student save(Student student);
    Optional<Student> findById(Long id);
}
