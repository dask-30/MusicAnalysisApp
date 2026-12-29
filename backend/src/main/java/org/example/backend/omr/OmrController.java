package org.example.backend.omr;

import java.util.List;
import org.example.backend.exceptions.EntityNotFoundException;
import org.example.backend.score.ScoreMapper;
import org.example.backend.score.ScoreService;
import org.example.backend.score.model.ScoreRequestDto;
import org.example.backend.score.model.ScoreResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class OmrController {

    private final OmrClient omrClient;
    private final ScoreService scoreService;
    private final ScoreMapper scoreMapper;

    public OmrController(OmrClient omrClient, ScoreService scoreService, ScoreMapper scoreMapper) {
        this.omrClient = omrClient;
        this.scoreService = scoreService;
        this.scoreMapper = scoreMapper;
    }

    @PostMapping(
            path = "/api/scores/photos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ScoreResponseDto createFromPhotos(
            @RequestParam String title, @RequestParam String composer, @RequestParam List<MultipartFile> photos)
            throws EntityNotFoundException {
        var file = new XmlMultipartFile("score.musicxml", omrClient.recognize(photos));
        var dto = new ScoreRequestDto(title, composer, file);
        return scoreMapper.toDto(scoreService.addScore(scoreMapper.fromDto(dto)));
    }

    @PutMapping(
            path = "/api/scores/{id}/photos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ScoreResponseDto updateFromPhotos(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String composer,
            @RequestParam List<MultipartFile> photos)
            throws EntityNotFoundException {
        scoreService.getScore(id);
        var file = new XmlMultipartFile("score.musicxml", omrClient.recognize(photos));
        var dto = new ScoreRequestDto(title, composer, file);
        return scoreMapper.toDto(scoreService.updateScore(id, scoreMapper.fromDto(dto)));
    }
}
