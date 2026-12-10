package com.hcl.assessment;

import java.util.Objects;

/**
 * Immutable student academic record.
 */
public record Student(
        int studentId,
        String studentName,
        String department,
        int semester,
        double subject1Marks,
        double subject2Marks,
        double subject3Marks
) {

    public Student {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive.");
        }

        studentName = Objects.requireNonNull(studentName, "Student name cannot be null.").strip();
        department = Objects.requireNonNull(department, "Department cannot be null.").strip();

        if (studentName.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be blank.");
        }

        if (department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be blank.");
        }

        if (semester <= 0) {
            throw new IllegalArgumentException("Semester must be positive.");
        }

        validateMarks(subject1Marks);
        validateMarks(subject2Marks);
        validateMarks(subject3Marks);
    }

    private static void validateMarks(double marks) {
        if (!Double.isFinite(marks) || marks < 0 || marks > 100) {
            throw new IllegalArgumentException(
                    "Subject marks must be between 0 and 100."
            );
        }
    }

    public double totalMarks() {
        return subject1Marks + subject2Marks + subject3Marks;
    }

    public double averageMarks() {
        return totalMarks() / 3.0;
    }

    public double percentage() {
        return (totalMarks() / 300.0) * 100.0;
    }
}
