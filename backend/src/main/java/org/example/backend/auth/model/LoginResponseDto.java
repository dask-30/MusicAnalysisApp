package org.example.backend.auth.model;

/**
 * Represents the data sent after successful log in
 */
public record LoginResponseDto(String token, Long userId) {}
