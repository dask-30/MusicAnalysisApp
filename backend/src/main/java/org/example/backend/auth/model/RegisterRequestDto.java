package org.example.backend.auth.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.example.backend.user.validation.StrongPassword;

public record RegisterRequestDto(
        @NotBlank(message = "Username is required!")
        @Pattern(regexp = "[^@\\s]+", message = "Username must not contain '@' or spaces")
        String username,

        @NotBlank(message = "Email is required!") @Email(message = "Invalid email!")
        String email,

        @NotBlank(message = "Password is required!") @StrongPassword
        String password) {}
