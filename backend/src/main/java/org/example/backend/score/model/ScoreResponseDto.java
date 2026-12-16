package org.example.backend.score.model;

import java.time.LocalDateTime;

public record ScoreResponseDto(
        Long id, String title, String composer, String fileName, Long fileSize, LocalDateTime uploadedAt) {}
