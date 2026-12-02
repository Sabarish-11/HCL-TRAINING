package com.hcl.assignment02;

import java.util.List;

public class Assignment02App {

    public static void main(String[] args) {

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

        StudentAnalytics analytics = new StudentAnalytics(students);

        System.out.println(analytics.generateReport());

        System.out.println("SEARCH RESULT");
        analytics.findStudentById(104)
                .ifPresentOrElse(
                        student -> System.out.println(
                                "Found: " + student.name()
                                        + " | Marks: " + student.marks()),
                        () -> System.out.println("Student not found.")
                );

        System.out.println("\nSEARCH FOR MISSING STUDENT");
        analytics.findStudentById(999)
                .ifPresentOrElse(
                        student -> System.out.println(
                                "Found: " + student.name()),
                        () -> System.out.println("Student not found.")
                );
    }
}