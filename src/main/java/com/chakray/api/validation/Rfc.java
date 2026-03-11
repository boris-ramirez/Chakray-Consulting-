package com.chakray.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = RfcValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Rfc {
    String message() default "Invalid RFC format. Expected: 3-4 letters + 6 digits (YYMMDD) + 3 alphanumeric chars";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
