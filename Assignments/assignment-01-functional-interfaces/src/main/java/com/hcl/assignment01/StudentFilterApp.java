package com.hcl.assignment01;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class StudentFilterApp {

    public static List<Student> getStudents() {
        return List.of(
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
    }

    public static List<Student> filterPassedStudents(List<Student> students) {
        Predicate<Student> passedPredicate =
                student -> student.marks() >= 50;

        return students.stream()
                .filter(passedPredicate)
                .toList();
    }

    public static String formatStudent(Student student) {
        return "ID: " + student.studentId()
                + " | Name: " + student.name()
                + " | Marks: " + student.marks();
    }

    public static void printPassedStudents(List<Student> students) {
        Predicate<Student> passedPredicate =
                student -> student.marks() >= 50;

        Function<Student, String> displayFunction =
                StudentFilterApp::formatStudent;

        Consumer<String> printConsumer = System.out::println;

        students.stream()
                .filter(passedPredicate)
                .map(displayFunction)
                .forEach(printConsumer);
    }

    public static void main(String[] args) {
        List<Student> students = getStudents();

        System.out.println("========== ALL STUDENTS ==========");

        students.forEach(student ->
                System.out.println(formatStudent(student)));

        System.out.println("\n========== PASSED STUDENTS ==========");

        printPassedStudents(students);

        long passedCount = filterPassedStudents(students).size();

        System.out.println("\nTotal students: " + students.size());
        System.out.println("Passed students: " + passedCount);
    }
}