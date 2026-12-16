package org.example.backend.user.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import org.example.backend.user.model.UserRole;

public class UserRoleValidator implements ConstraintValidator<ValidUserRole, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return Arrays.stream(UserRole.values()).anyMatch(role -> role.name().equals(value));
    }
}
