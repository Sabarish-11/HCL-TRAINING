package com.hcl.assignment06.repository;

import com.hcl.assignment06.entity.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    List<Student> findAll();
    Optional<Student> findById(Long id);
    Optional<Student> findByEmail(String email);
    Student save(Student student);
    void deleteById(Long id);
}
