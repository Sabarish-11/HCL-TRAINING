package com.hcl.assignment08.service;

import com.hcl.assignment08.dto.StudentRequest;
import com.hcl.assignment08.dto.StudentResponse;
import com.hcl.assignment08.exception.StudentNotFoundException;
import com.hcl.assignment08.model.Grade;
import com.hcl.assignment08.model.Student;
import com.hcl.assignment08.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GradeCalculator gradeCalculator;

    @InjectMocks
    private StudentService studentService;

    @Test
    void returnsStudentWhenRepositoryFindsRequestedId() {
        Student student = new Student(7L, "Asha Nair", 82, Grade.DISTINCTION);
        when(studentRepository.findById(7L)).thenReturn(Optional.of(student));

        StudentResponse result = studentService.findById(7L);

        assertEquals(new StudentResponse(7L, "Asha Nair", 82, Grade.DISTINCTION), result);
        verify(studentRepository).findById(7L);
        verifyNoMoreInteractions(studentRepository);
    }

    @Test
    void throwsNotFoundWhenRepositoryHasNoMatchingStudent() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        StudentNotFoundException exception = assertThrows(
                StudentNotFoundException.class, () -> studentService.findById(99L));

        assertEquals("Student with ID 99 was not found", exception.getMessage());
        verify(studentRepository).findById(99L);
        verifyNoMoreInteractions(studentRepository);
    }

    @Test
    void calculatesGradeAndSavesTrimmedStudentOnCreate() {
        Student savedStudent = new Student(8L, "Ravi Kumar", 75, Grade.DISTINCTION);
        when(gradeCalculator.calculateGrade(75)).thenReturn(Grade.DISTINCTION);
        when(studentRepository.save(new Student(null, "Ravi Kumar", 75, Grade.DISTINCTION)))
                .thenReturn(savedStudent);

        StudentResponse result = studentService.create(new StudentRequest(" Ravi Kumar ", 75));

        assertEquals(new StudentResponse(8L, "Ravi Kumar", 75, Grade.DISTINCTION), result);
        verify(gradeCalculator).calculateGrade(75);
        verify(studentRepository).save(new Student(null, "Ravi Kumar", 75, Grade.DISTINCTION));
        verifyNoMoreInteractions(studentRepository);
    }
}
