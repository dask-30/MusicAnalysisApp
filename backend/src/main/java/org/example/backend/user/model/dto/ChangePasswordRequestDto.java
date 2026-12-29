package org.example.backend.user.model.dto;

import jakarta.validation.constraints.NotBlank;
import org.example.backend.user.validation.StrongPassword;

public record ChangePasswordRequestDto(
        @NotBlank String oldPassword,

        @NotBlank(message = "Password is required!") @StrongPassword
        String newPassword) {}
