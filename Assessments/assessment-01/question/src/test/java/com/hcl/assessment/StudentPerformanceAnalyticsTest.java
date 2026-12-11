package com.hcl.assessment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class StudentPerformanceAnalyticsTest {

    private StudentPerformanceAnalytics analytics;

    @BeforeEach
    void setUp() {
        List<Student> students = List.of(
                new Student(1001, "Aarav", "CSE", 5, 92, 88, 95),
                new Student(1002, "Diya", "CSE", 5, 78, 82, 80),
                new Student(1003, "Kabir", "ECE", 4, 65, 72, 70),
                new Student(1004, "Meera", "ECE", 4, 88, 91, 85),
                new Student(1005, "Arjun", "MECH", 3, 74, 76, 78),
                new Student(1006, "Ananya", "IT", 5, 95, 93, 97),
                new Student(1007, "Vikram", "IT", 5, 68, 70, 72),
                new Student(1008, "Nisha", "CSE", 5, 85, 79, 90),
                new Student(1009, "Rohan", "MECH", 3, 58, 64, 60),
                new Student(1010, "Sara", "ECE", 4, 80, 77, 83)
        );

        analytics = new StudentPerformanceAnalytics(students);
    }

    @Test
    void shouldStoreAllTenStudents() {
        assertEquals(10, analytics.getAllStudents().size());
    }

    @Test
    void shouldFilterStudentsScoringAbove75Percent() {
        List<Student> result = analytics.getStudentsAbove75Percent();

        assertEquals(7, result.size());

        assertTrue(result.stream()
                .allMatch(student -> student.percentage() > 75.0));
    }

    @Test
    void shouldCalculateOverallAverage() {
        assertTrue(analytics.calculateOverallAverage().isPresent());

        assertEquals(
                79.50,
                analytics.calculateOverallAverage().getAsDouble(),
                0.001
        );
    }

    @Test
    void shouldFindStudentWithHighestTotalMarks() {
        Student topper = analytics.findTopper().orElseThrow();

        assertEquals(1006, topper.studentId());
        assertEquals("Ananya", topper.studentName());
        assertEquals(285.0, topper.totalMarks(), 0.001);
    }

    @Test
    void shouldFindStudentUsingOptional() {
        assertTrue(analytics.findStudentById(1004).isPresent());
        assertEquals(
                "Meera",
                analytics.findStudentById(1004).orElseThrow().studentName()
        );

        assertTrue(analytics.findStudentById(9999).isEmpty());
    }

    @Test
    void shouldGroupStudentsByDepartment() {
        Map<String, List<Student>> grouped = analytics.groupByDepartment();

        assertEquals(4, grouped.size());
        assertEquals(3, grouped.get("CSE").size());
        assertEquals(3, grouped.get("ECE").size());
        assertEquals(2, grouped.get("IT").size());
        assertEquals(2, grouped.get("MECH").size());
    }

    @Test
    void shouldSortStudentsByTotalMarksDescending() {
        List<Student> sorted = analytics.getStudentsSortedByTotalMarks();

        assertEquals(10, sorted.size());
        assertEquals(1006, sorted.get(0).studentId());
        assertEquals(1001, sorted.get(1).studentId());
        assertEquals(1002, sorted.get(4).studentId());
    }

    @Test
    void shouldProtectImmutableCollections() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> analytics.getAllStudents().add(
                        new Student(1011, "Test", "CSE", 1, 70, 70, 70)
                )
        );

        Map<String, List<Student>> grouped = analytics.groupByDepartment();

        assertThrows(
                UnsupportedOperationException.class,
                () -> grouped.put("CIVIL", List.of())
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> grouped.get("CSE").add(
                        new Student(1011, "Test", "CSE", 1, 70, 70, 70)
                )
        );
    }

    @Test
    void shouldGenerateDepartmentReportAsynchronously() throws Exception {
        List<StudentPerformanceAnalytics.DepartmentPerformanceReport> reports =
                analytics.generateDepartmentPerformanceReportAsync()
                        .get(5, TimeUnit.SECONDS);

        assertEquals(4, reports.size());

        StudentPerformanceAnalytics.DepartmentPerformanceReport cseReport =
                reports.stream()
                        .filter(report -> report.department().equals("CSE"))
                        .findFirst()
                        .orElseThrow();

        assertEquals(3, cseReport.studentCount());
        assertEquals(85.444444, cseReport.averagePercentage(), 0.001);
        assertEquals(91.666667, cseReport.highestPercentage(), 0.001);
    }

    @Test
    void shouldRejectDuplicateStudentIds() {
        Student student = new Student(
                2001, "Test One", "CSE", 1, 70, 70, 70
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new StudentPerformanceAnalytics(List.of(student, student))
        );
    }
}