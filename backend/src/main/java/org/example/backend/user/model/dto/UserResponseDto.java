package org.example.backend.user.model.dto;

import org.example.backend.user.model.UserRole;

public record UserResponseDto(Long id, String username, String email, UserRole userRole) {}
