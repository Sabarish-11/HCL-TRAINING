package com.hcl.assignment02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.*;

class StudentAnalyticsTest {

    private StudentAnalytics analytics;

    @BeforeEach
    void setUp() {
        List<Student> students = List.of(
                new Student(101, "Arun", 85),
                new Student(102, "Bala", 42),
                new Student(103, "Charan", 67),
                new Student(104, "Divya", 91),
                new Student(105, "Eswar", 49),
                new Student(106, "Farah", 73),
                new Student(107, "Gokul", 55),
                new Student(108, "Hari", 38),
                new Student(109, "Isha", 100),
                new Student(110, "Kiran", 50)
        );

        analytics = new StudentAnalytics(students);
    }

    @Test
    void shouldCountPassedStudents() {
        assertEquals(7, analytics.getPassedCount());
    }

    @Test
    void shouldFindHighestScoringStudent() {
        Optional<Student> highest = analytics.getHighestScoringStudent();

        assertTrue(highest.isPresent());
        assertEquals("Isha", highest.get().name());
        assertEquals(100, highest.get().marks());
    }

    @Test
    void shouldCalculateAverageMarks() {
        OptionalDouble average = analytics.getAverageMarks();

        assertTrue(average.isPresent());
        assertEquals(65.0, average.getAsDouble(), 0.001);
    }

    @Test
    void shouldFindStudentById() {
        Optional<Student> result = analytics.findStudentById(104);

        assertTrue(result.isPresent());
        assertEquals("Divya", result.get().name());
    }

    @Test
    void shouldReturnEmptyWhenStudentDoesNotExist() {
        assertTrue(analytics.findStudentById(999).isEmpty());
    }

    @Test
    void shouldAssignGradesUsingSwitchExpression() {
        assertEquals("A", analytics.getGrade(95));
        assertEquals("B", analytics.getGrade(85));
        assertEquals("C", analytics.getGrade(75));
        assertEquals("D", analytics.getGrade(65));
        assertEquals("E", analytics.getGrade(55));
        assertEquals("F", analytics.getGrade(40));
        assertEquals("A", analytics.getGrade(100));
    }

    @Test
    void shouldGenerateReport() {
        String report = analytics.generateReport();

        assertTrue(report.contains("Total Students : 10"));
        assertTrue(report.contains("Passed Students: 7"));
        assertTrue(report.contains("Isha (100)"));
        assertTrue(report.contains("Average Marks  : 65.00"));
    }

    @Test
    void shouldRejectInvalidMarks() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Student(111, "Test", 101)
        );
    }
}