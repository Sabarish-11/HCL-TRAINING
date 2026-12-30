package com.hcl.assignment10.builder;

import com.hcl.assignment10.model.Student;

public class StudentBuilder {
    private Long id;
    private String name;
    private String email;

    public StudentBuilder id(Long id) {
        this.id = id;
        return this;
    }

    public StudentBuilder name(String name) {
        this.name = name;
        return this;
    }

    public StudentBuilder email(String email) {
        this.email = email;
        return this;
    }

    public Student build() {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return new Student(id, name, email);
    }
}
