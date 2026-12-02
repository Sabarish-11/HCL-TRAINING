package com.hcl.assignment02;

import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Optional;
import java.util.stream.Collectors;

public class StudentAnalytics {

    private final List<Student> students;

    public StudentAnalytics(List<Student> students) {
        if (students == null || students.isEmpty()) {
            throw new IllegalArgumentException("Student list cannot be null or empty.");
        }
        this.students = List.copyOf(students);
    }

    public long getPassedCount() {
        return students.stream()
                .filter(student -> student.marks() >= 50)
                .count();
    }

    public Optional<Student> getHighestScoringStudent() {
        return students.stream()
                .max(Comparator.comparingInt(Student::marks));
    }

    public OptionalDouble getAverageMarks() {
        return students.stream()
                .mapToInt(Student::marks)
                .average();
    }

    public Optional<Student> findStudentById(int studentId) {
        return students.stream()
                .filter(student -> student.studentId() == studentId)
                .findFirst();
    }

    public String getGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }

        return switch (marks / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }

    public String generateReport() {
        Optional<Student> highest = getHighestScoringStudent();
        OptionalDouble average = getAverageMarks();

        String highestStudent = highest
                .map(student -> student.name() + " (" + student.marks() + ")")
                .orElse("Not available");

        String averageMarks = average.isPresent()
                ? String.format("%.2f", average.getAsDouble())
                : "Not available";

        String studentDetails = students.stream()
                .map(student -> String.format(
                        "ID: %d | Name: %s | Marks: %d | Grade: %s",
                        student.studentId(),
                        student.name(),
                        student.marks(),
                        getGrade(student.marks())))
                .collect(Collectors.joining(System.lineSeparator()));

        return """
                ========================================
                         STUDENT ANALYTICS REPORT
                ========================================
                Total Students : %d
                Passed Students: %d
                Highest Scorer : %s
                Average Marks  : %s

                STUDENT DETAILS
                ----------------------------------------
                %s
                ========================================
                """.formatted(
                students.size(),
                getPassedCount(),
                highestStudent,
                averageMarks,
                studentDetails);
    }
}