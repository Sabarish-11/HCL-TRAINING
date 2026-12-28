package com.hcl.assignment08.service;

import com.hcl.assignment08.exception.InvalidMarksException;
import com.hcl.assignment08.model.Grade;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GradeCalculatorTest {

    private final GradeCalculator gradeCalculator = new GradeCalculator();

    @ParameterizedTest(name = "marks {0} produce {1}")
    @CsvSource({
            "0, FAIL",
            "49, FAIL",
            "50, PASS",
            "74, PASS",
            "75, DISTINCTION",
            "100, DISTINCTION"
    })
    void calculatesGradeAtEveryBoundary(int marks, Grade expectedGrade) {
        assertEquals(expectedGrade, gradeCalculator.calculateGrade(marks));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101})
    void rejectsMarksOutsideTheValidRange(int marks) {
        assertThrows(InvalidMarksException.class, () -> gradeCalculator.calculateGrade(marks));
    }
}
