package com.hcl.assignment06.exception;

public class InvalidStudentRequestException extends RuntimeException {
    public InvalidStudentRequestException(String message) {
        super(message);
    }
}
