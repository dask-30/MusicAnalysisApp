package org.example.backend.user.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.example.backend.user.validation.StrongPassword;
import org.example.backend.user.validation.ValidUserRole;

public record UserRequestDto(
        @NotBlank(message = "Username is required!")
        @Size(max = 255, message = "Username must be at most 255 characters!")
        String username,

        @NotBlank(message = "Email is required!")
        @Email(message = "Invalid email!")
        @Size(max = 255, message = "Email must be at most 255 characters!")
        String email,

        @NotBlank(message = "Password is required!") @StrongPassword
        String password,

        @NotBlank(message = "Role is required!") @ValidUserRole
        String userRole) {}
