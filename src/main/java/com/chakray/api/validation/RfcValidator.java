package com.chakray.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validates Mexican RFC (Registro Federal de Contribuyentes).
 * Format: 3-4 letters + 6 digits (YYMMDD birthdate) + 3 alphanumeric homoclave chars.
 * Examples: AARR990101XXX (individual), AAR990101XXX (company)
 */
public class RfcValidator implements ConstraintValidator<Rfc, String> {

    // 3-4 uppercase letters (Ñ and & allowed), 6 digits, 3 alphanumeric
    private static final Pattern RFC_PATTERN =
            Pattern.compile("^[A-ZÑ&]{3,4}\\d{6}[A-Z0-9]{3}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) return true; // let @NotBlank handle null/empty
        return RFC_PATTERN.matcher(value.toUpperCase()).matches();
    }
}
