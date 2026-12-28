package com.hcl.assignment08.service;

import com.hcl.assignment08.exception.InvalidMarksException;
import com.hcl.assignment08.model.Grade;
import org.springframework.stereotype.Service;

@Service
public class GradeCalculator {

    public Grade calculateGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new InvalidMarksException(marks);
        }
        if (marks < 50) {
            return Grade.FAIL;
        }
        if (marks < 75) {
            return Grade.PASS;
        }
        return Grade.DISTINCTION;
    }
}
