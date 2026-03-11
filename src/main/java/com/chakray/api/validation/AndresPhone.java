package com.chakray.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AndresPhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface AndresPhone {
    String message() default "Invalid phone number. Must contain exactly 10 digits. " +
            "Optional country code (+1 to +999) is allowed. Example: +1 55 555 555 55";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
