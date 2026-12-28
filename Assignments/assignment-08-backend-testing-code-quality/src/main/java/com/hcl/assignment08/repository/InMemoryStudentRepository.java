package com.hcl.assignment08.repository;

import com.hcl.assignment08.model.Student;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryStudentRepository implements StudentRepository {

    private final ConcurrentMap<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Student save(Student student) {
        long id = student.id() == null ? nextId.getAndIncrement() : student.id();
        Student saved = new Student(id, student.name(), student.marks(), student.grade());
        students.put(id, saved);
        return saved;
    }

    @Override
    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(students.get(id));
    }
}
