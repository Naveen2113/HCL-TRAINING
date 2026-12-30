package com.example.booksapi.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true; // Required fields use @NotBlank separately.
        String isbn = value.replaceAll("[-\\s]", "");
        if (isbn.length() == 13 && isbn.matches("\\d{13}")) {
            int sum = 0;
            for (int i = 0; i < 12; i++) sum += (isbn.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
            return (10 - (sum % 10)) % 10 == isbn.charAt(12) - '0';
        }
        if (isbn.length() == 10 && isbn.matches("\\d{9}[\\dX]")) {
            int sum = 0;
            for (int i = 0; i < 10; i++) {
                int digit = i == 9 && isbn.charAt(i) == 'X' ? 10 : isbn.charAt(i) - '0';
                sum += digit * (10 - i);
            }
            return sum % 11 == 0;
        }
        return false;
    }
}
