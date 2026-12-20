package com.hcltraining.booksapi;

import com.hcltraining.booksapi.validation.IsbnValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IsbnValidatorTests {
    private final IsbnValidator validator = new IsbnValidator();

    @Test
    void acceptsValidIsbn10AndIsbn13WithSeparators() {
        assertTrue(validator.isValid("0-306-40615-2", null));
        assertTrue(validator.isValid("978 0 134685 991", null));
    }

    @Test
    void acceptsIsbn10WithXCheckDigit() {
        assertTrue(validator.isValid("080442957X", null));
    }

    @Test
    void rejectsInvalidChecksumsAndMalformedValues() {
        assertFalse(validator.isValid("0306406153", null));
        assertFalse(validator.isValid("9780134685992", null));
        assertFalse(validator.isValid("not-an-isbn", null));
    }

    @Test
    void leavesMissingValuesToNotBlank() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("  ", null));
    }
}
