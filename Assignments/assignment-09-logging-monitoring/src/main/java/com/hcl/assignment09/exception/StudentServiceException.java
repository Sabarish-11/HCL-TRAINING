package com.hcl.assignment09.exception;

public class StudentServiceException extends RuntimeException {
    public StudentServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
