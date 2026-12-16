package org.example.backend.user.model;

public record UserResponseDto(Long id, String username, String email, UserRole userRole) {}
