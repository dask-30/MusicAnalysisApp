package org.example.backend.score;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.nio.charset.StandardCharsets;
import org.example.backend.exceptions.EntityNotFoundException;
import org.example.backend.score.model.Score;
import org.example.backend.score.model.ScoreRequestDto;
import org.example.backend.score.model.ScoreResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private static final MediaType MXL_MEDIA_TYPE = MediaType.parseMediaType("application/vnd.recordare.musicxml");

    private final ScoreService scoreService;
    private final ScoreMapper scoreMapper;

    public ScoreController(ScoreService scoreService, ScoreMapper scoreMapper) {
        this.scoreService = scoreService;
        this.scoreMapper = scoreMapper;
    }

    @GetMapping
    public ResponseEntity<Page<ScoreResponseDto>> getScores(
            @RequestParam Long ownerId,
            @RequestParam(defaultValue = "0") @PositiveOrZero(message = "page number must be greater or equal to 0")
            int pageNumber,
            @RequestParam(defaultValue = "10") @Positive(message = "page size must be greater than 0") int pageSize) {
        return ResponseEntity.ok(
                scoreService.getScores(ownerId, pageNumber, pageSize).map(scoreMapper::toDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScoreResponseDto> getScore(@PathVariable Long id) throws EntityNotFoundException {
        return ResponseEntity.ok(scoreMapper.toDto(scoreService.getScore(id)));
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> getScoreFile(@PathVariable Long id) throws EntityNotFoundException {
        Score score = scoreService.getScore(id);
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(score.getFileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MXL_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(score.getContent());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ScoreResponseDto> createScore(@Valid @ModelAttribute ScoreRequestDto dto)
            throws EntityNotFoundException {
        Score score = scoreService.addScore(scoreMapper.fromDto(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(scoreMapper.toDto(score));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ScoreResponseDto> updateScore(
            @PathVariable Long id, @Valid @ModelAttribute ScoreRequestDto dto) throws EntityNotFoundException {
        Score score = scoreService.updateScore(id, scoreMapper.fromDto(dto));
        return ResponseEntity.ok(scoreMapper.toDto(score));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScore(@PathVariable Long id) throws EntityNotFoundException {
        scoreService.deleteScore(id);
        return ResponseEntity.noContent().build();
    }
}