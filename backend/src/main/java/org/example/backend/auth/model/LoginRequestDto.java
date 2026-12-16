package org.example.backend.auth.model;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(
        @NotBlank(message = "Username or email is required!")
        String identifier,

        @NotBlank(message = "Password is required!") String password) {}
