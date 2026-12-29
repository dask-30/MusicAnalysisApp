package org.example.backend.user.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequestDto(
        @NotBlank(message = "Username is required!")
        @Size(max = 255, message = "Username must be at most 255 characters!")
        String username,

        @NotBlank(message = "Email must be at most 255 characters!")
        @Email(message = "Invalid email!")
        @Size(max = 255, message = "Email must be at most 255 characters!")
        String email) {}
