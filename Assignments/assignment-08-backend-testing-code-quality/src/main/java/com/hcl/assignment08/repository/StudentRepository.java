package com.hcl.assignment08.repository;

import com.hcl.assignment08.model.Student;

import java.util.Optional;

public interface StudentRepository {

    Student save(Student student);

    Optional<Student> findById(Long id);
}
