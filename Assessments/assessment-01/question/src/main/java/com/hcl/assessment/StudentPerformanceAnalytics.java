package com.hcl.assessment;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.TreeMap;
import java.util.HashSet;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Provides student performance analytics using Java Streams.
 */
public class StudentPerformanceAnalytics {

    private final List<Student> students;

    public StudentPerformanceAnalytics(List<Student> students) {
        Objects.requireNonNull(students, "Student list cannot be null.");

        this.students = List.copyOf(students);

        if (this.students.isEmpty()) {
            throw new IllegalArgumentException("Student list cannot be empty.");
        }

        Set<Integer> studentIds = new HashSet<>();

        for (Student student : this.students) {
            if (!studentIds.add(student.studentId())) {
                throw new IllegalArgumentException(
                        "Duplicate student ID: " + student.studentId()
                );
            }
        }
    }

    /**
     * Returns all student records.
     */
    public List<Student> getAllStudents() {
        return students;
    }

    /**
     * Filters students scoring more than 75 percent.
     */
    public List<Student> getStudentsAbove75Percent() {
        Predicate<Student> above75Percent =
                student -> student.percentage() > 75.0;

        return students.stream()
                .filter(above75Percent)
                .toList();
    }

    /**
     * Calculates the average of all students' average subject marks.
     */
    public OptionalDouble calculateOverallAverage() {
        return students.stream()
                .mapToDouble(Student::averageMarks)
                .average();
    }

    /**
     * Finds the student with the highest total marks.
     */
    public Optional<Student> findTopper() {
        return students.stream()
                .max(java.util.Comparator.comparingDouble(Student::totalMarks));
    }

    /**
     * Finds a student by ID.
     * Optional.empty() is returned when the student is unavailable.
     */
    public Optional<Student> findStudentById(int studentId) {
        return students.stream()
                .filter(student -> student.studentId() == studentId)
                .findFirst();
    }

    /**
     * Groups students by department.
     * Both the returned map and its student lists are immutable.
     */
    public Map<String, List<Student>> groupByDepartment() {
        Map<String, List<Student>> groupedStudents = students.stream()
                .collect(Collectors.groupingBy(
                        Student::department,
                        TreeMap::new,
                        Collectors.toUnmodifiableList()
                ));

        return Collections.unmodifiableMap(groupedStudents);
    }

    /**
     * Sorts students by total marks in descending order.
     * Student name is used as a secondary sorting criterion.
     */
    public List<Student> getStudentsSortedByTotalMarks() {
        return students.stream()
                .sorted(
                        java.util.Comparator
                                .comparingDouble(Student::totalMarks)
                                .reversed()
                                .thenComparing(Student::studentName)
                )
                .toList();
    }

    /**
     * Creates a department-wise performance report.
     */
    public List<DepartmentPerformanceReport>
    generateDepartmentPerformanceReport() {

        return groupByDepartment().entrySet().stream()
                .map(entry -> {
                    List<Student> departmentStudents = entry.getValue();

                    double averagePercentage = departmentStudents.stream()
                            .mapToDouble(Student::percentage)
                            .average()
                            .orElse(0.0);

                    double highestPercentage = departmentStudents.stream()
                            .mapToDouble(Student::percentage)
                            .max()
                            .orElse(0.0);

                    return new DepartmentPerformanceReport(
                            entry.getKey(),
                            departmentStudents.size(),
                            averagePercentage,
                            highestPercentage
                    );
                })
                .toList();
    }

    /**
     * Generates the department performance report asynchronously.
     */
    public CompletableFuture<List<DepartmentPerformanceReport>>
    generateDepartmentPerformanceReportAsync() {

        return CompletableFuture.supplyAsync(
                this::generateDepartmentPerformanceReport
        );
    }

    /**
     * Immutable department performance summary.
     */
    public record DepartmentPerformanceReport(
            String department,
            int studentCount,
            double averagePercentage,
            double highestPercentage
    ) {
    }
}
