package com.hcl.studentrecord;

import java.util.List;
import java.util.Optional;

public class StudentRecordApp {

    public static void main(String[] args) {

        List<StudentRecord> students = List.of(
                new StudentRecord(101, "Arun"),
                new StudentRecord(102, "Bala"),
                new StudentRecord(103, "Charan")
        );

        System.out.println("STUDENT RECORD APPLICATION");
        System.out.println("--------------------------");

        students.forEach(student ->
                System.out.printf(
                        "ID: %d | Name: %s%n",
                        student.studentId(),
                        student.name()
                )
        );

        System.out.println("--------------------------");
        System.out.println("Total students: " + students.size());

        int searchId = 102;

        Optional<StudentRecord> result = students.stream()
                .filter(student -> student.studentId() == searchId)
                .findFirst();

        System.out.println("\nSTUDENT SEARCH");

        result.ifPresentOrElse(
                student -> System.out.println(
                        "Found: " + student.studentId() + " - " + student.name()
                ),
                () -> System.out.println("Student ID " + searchId + " not found.")
        );
    }
}