package org.example.backend.score.model;

import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record ScoreRequestDto(
        @Size(max = 255, message = "Title must be at most 255 characters!")
        String title,

        @Size(max = 255, message = "Composer must be at most 255 characters!")
        String composer,

        MultipartFile file) {}
