package com.hcl.assessment;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class StudentPerformanceApplication {

    public static void main(String[] args) {

        // 1. Create at least 10 student records.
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

        StudentPerformanceAnalytics analytics =
                new StudentPerformanceAnalytics(students);

        // 2. Display all students.
        System.out.println("\n========== ALL STUDENT RECORDS ==========");
        analytics.getAllStudents()
                .forEach(StudentPerformanceApplication::printStudent);

        // 3. Filter students scoring above 75%.
        System.out.println("\n========== STUDENTS ABOVE 75% ==========");
        analytics.getStudentsAbove75Percent()
                .forEach(StudentPerformanceApplication::printStudent);

        // 4. Calculate overall average marks.
        System.out.println("\n========== OVERALL AVERAGE ==========");
        analytics.calculateOverallAverage()
                .ifPresentOrElse(
                        average -> System.out.printf(
                                Locale.ROOT, "Average percentage: %.2f%%%n", average),
                        () -> System.out.println("No student records available.")
                );

        // 5. Identify the topper using Optional.
        System.out.println("\n========== TOPPER ==========");
        analytics.findTopper()
                .ifPresentOrElse(
                        StudentPerformanceApplication::printStudent,
                        () -> System.out.println("No topper available.")
                );

        // 6. Handle unavailable student records using Optional.
        System.out.println("\n========== STUDENT SEARCH ==========");
        analytics.findStudentById(1004)
                .ifPresentOrElse(
                        StudentPerformanceApplication::printStudent,
                        () -> System.out.println("Student not found.")
                );

        analytics.findStudentById(9999)
                .ifPresentOrElse(
                        StudentPerformanceApplication::printStudent,
                        () -> System.out.println("Student ID 9999 not found.")
                );

        // 7. Group students by department.
        System.out.println("\n========== DEPARTMENT-WISE STUDENTS ==========");
        for (Map.Entry<String, List<Student>> entry :
                analytics.groupByDepartment().entrySet()) {

            System.out.println("\nDepartment: " + entry.getKey());

            entry.getValue().forEach(
                    student -> System.out.println(
                            student.studentId() + " - " + student.studentName()
                    )
            );
        }

        // 8. Sort students by total marks in descending order.
        System.out.println("\n========== STUDENTS SORTED BY TOTAL MARKS ==========");
        analytics.getStudentsSortedByTotalMarks()
                .forEach(StudentPerformanceApplication::printStudent);

        // 9. Generate department-wise performance asynchronously.
        System.out.println("\n========== ASYNC DEPARTMENT PERFORMANCE REPORT ==========");
        CompletableFuture<Void> reportFuture =
                analytics.generateDepartmentPerformanceReportAsync()
                        .thenAccept(reports -> reports.forEach(report ->
                                System.out.printf(
                                        Locale.ROOT,
                                        "Department: %-5s | Students: %d | Average: %.2f%% | Highest: %.2f%%%n",
                                        report.department(),
                                        report.studentCount(),
                                        report.averagePercentage(),
                                        report.highestPercentage()
                                )
                        ));

        reportFuture.join();

        System.out.println("\n========== APPLICATION COMPLETED ==========");
    }

    private static void printStudent(Student student) {
        System.out.printf(
                Locale.ROOT,
                "ID: %d | Name: %-8s | Department: %-5s | Semester: %d | "
                        + "Marks: %.1f, %.1f, %.1f | Total: %.1f/300 | Average: %.2f%%%n",
                student.studentId(),
                student.studentName(),
                student.department(),
                student.semester(),
                student.subject1Marks(),
                student.subject2Marks(),
                student.subject3Marks(),
                student.totalMarks(),
                student.percentage()
        );
    }
}
