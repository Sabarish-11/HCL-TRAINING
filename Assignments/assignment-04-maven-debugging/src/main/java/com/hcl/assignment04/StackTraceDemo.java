package com.hcl.assignment04;

public class StackTraceDemo {

    public static void main(String[] args) {
        StudentLookupService service = new StudentLookupService();

        // Intentional error: null student ID.
        service.findById(null);
    }
}

class StudentLookupService {

    public String findById(String studentId) {
        return "Student ID: " + studentId.trim();
    }
}