package com.hcl.assignment06.controller;

import com.hcl.assignment06.dto.StudentPatchRequest;
import com.hcl.assignment06.dto.StudentRequest;
import com.hcl.assignment06.dto.StudentResponse;
import com.hcl.assignment06.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Create, retrieve, update, and delete student records")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(summary = "List students", description = "Returns all student records in ID order")
    public ResponseEntity<List<StudentResponse>> findAll() {
        return ResponseEntity.ok(studentService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student", description = "Returns one student by ID")
    public ResponseEntity<StudentResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create a student", description = "Creates a student and returns its assigned ID")
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = studentService.create(request);
        return ResponseEntity.created(URI.create("/api/students/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a student", description = "Replaces all editable fields for a student")
    public ResponseEntity<StudentResponse> replace(@PathVariable Long id,
                                                   @Valid @RequestBody StudentRequest request) {
        return ResponseEntity.ok(studentService.replace(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update selected student fields", description = "Updates only fields included in the request")
    public ResponseEntity<StudentResponse> patch(@PathVariable Long id,
                                                 @Valid @RequestBody StudentPatchRequest request) {
        return ResponseEntity.ok(studentService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student", description = "Deletes the student with the supplied ID")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
