package org.example.backend.user.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UserRoleValidator.class)
@Documented
public @interface ValidUserRole {

    String message() default "Invalid type. Allowed values: ADMIN, USER.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
