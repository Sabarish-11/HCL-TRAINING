package com.hcltraining.booksapi.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public final class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // @NotBlank reports missing required ISBNs separately.
        }

        String normalized = value.replace("-", "").replace(" ", "");
        if (normalized.length() == 10) {
            return isValidIsbn10(normalized);
        }
        if (normalized.length() == 13) {
            return isValidIsbn13(normalized);
        }
        return false;
    }

    private boolean isValidIsbn10(String isbn) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            char digit = isbn.charAt(i);
            if (!Character.isDigit(digit)) return false;
            sum += (digit - '0') * (10 - i);
        }
        char check = isbn.charAt(9);
        int checkValue;
        if (check == 'X' || check == 'x') checkValue = 10;
        else if (Character.isDigit(check)) checkValue = check - '0';
        else return false;
        sum += checkValue;
        return sum % 11 == 0;
    }

    private boolean isValidIsbn13(String isbn) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char digit = isbn.charAt(i);
            if (!Character.isDigit(digit)) return false;
            int value = digit - '0';
            sum += value * (i % 2 == 0 ? 1 : 3);
        }
        return sum % 10 == 0;
    }
}
