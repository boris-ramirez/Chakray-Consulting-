package com.chakray.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * AndresFormat phone validation:
 *  - Core local number must be exactly 10 digits.
 *  - Optional country code prefix: + followed by 1-3 digits (e.g. +1, +52, +999).
 *  - Spaces and hyphens are allowed as separators.
 *  - Examples of valid phones:
 *      5512345678
 *      +1 55 555 555 55
 *      +52-55-1234-5678
 *      +999 5512345678
 */
public class AndresPhoneValidator implements ConstraintValidator<AndresPhone, String> {

    @Override
    public boolean isValid(String phone, ConstraintValidatorContext context) {
        if (phone == null || phone.isBlank()) return true; // let @NotBlank handle null/empty

        String remaining = phone.trim();

        // Strip optional country code: +<1-3 digits> followed by optional space
        if (remaining.startsWith("+")) {
            remaining = remaining.replaceFirst("^\\+\\d{1,3}\\s?", "");
        }

        // Strip spaces and hyphens
        String digitsOnly = remaining.replaceAll("[\\s\\-]", "");

        // Core local number must be exactly 10 digits
        return digitsOnly.matches("^\\d{10}$");
    }
}
