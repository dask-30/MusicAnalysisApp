package org.example.backend.score;

import org.example.backend.exceptions.EntityNotFoundException;
import org.example.backend.score.model.Score;
import org.example.backend.user.UserService;
import org.example.backend.utils.ChecksumUtils;
import org.example.backend.utils.musicxml.MusicXmlProcessor;
import org.example.backend.utils.musicxml.ProcessedScore;
import org.example.backend.utils.security.Ownership;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ScoreService {

    private static final String DEFAULT_TITLE = "Untitled";
    private static final String DEFAULT_FILE_NAME = "score.mxl";

    private final ScoreRepository scoreRepository;
    private final UserService userService;
    private final MusicXmlProcessor musicXmlProcessor;

    public ScoreService(ScoreRepository scoreRepository, UserService userService, MusicXmlProcessor musicXmlProcessor) {
        this.scoreRepository = scoreRepository;
        this.userService = userService;
        this.musicXmlProcessor = musicXmlProcessor;
    }

    public Page<Score> getScores(Long ownerId, int pageNumber, int pageSize) {
        Ownership.checkOwnership(ownerId);
        return scoreRepository.findAllByOwnerId(ownerId, PageRequest.of(pageNumber, pageSize));
    }

    public Score getScore(Long id) throws EntityNotFoundException {
        Score score = scoreRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Score with id " + id + " not found"));
        Ownership.checkOwnership(score.getOwner().getId());
        return score;
    }

    @Transactional
    public Score addScore(Score score) throws EntityNotFoundException {
        score.setOwner(userService.getUser(Ownership.getCurrentUser().getId()));
        applyFile(score, score.getContent(), score.getFileName());
        return scoreRepository.save(score);
    }

    @Transactional
    public Score updateScore(Long id, Score changes) throws EntityNotFoundException {
        Score existing = getScore(id);
        if (StringUtils.hasText(changes.getTitle())) {
            existing.setTitle(changes.getTitle());
        }
        if (StringUtils.hasText(changes.getComposer())) {
            existing.setComposer(changes.getComposer());
        }
        if (changes.getContent() != null) {
            applyFile(existing, changes.getContent(), changes.getFileName());
        }
        return existing;
    }

    @Transactional
    public void deleteScore(Long id) throws EntityNotFoundException {
        scoreRepository.delete(getScore(id));
    }

    private void applyFile(Score score, byte[] upload, String fileName) {
        ProcessedScore processed = musicXmlProcessor.process(upload);
        String checksum = ChecksumUtils.sha256(processed.mxl());
        ensureNotDuplicate(score, checksum);

        score.setContent(processed.mxl());
        score.setFileSize((long) processed.mxl().length);
        score.setChecksum(checksum);
        score.setFileName(toMxlFileName(fileName));
        fillMissingMetadata(score, processed);
    }

    private void ensureNotDuplicate(Score score, String checksum) {
        Long ownerId = score.getOwner().getId();
        boolean duplicate = score.getId() == null
                ? scoreRepository.existsByOwnerIdAndChecksum(ownerId, checksum)
                : scoreRepository.existsByOwnerIdAndChecksumAndIdNot(ownerId, checksum, score.getId());
        if (duplicate) {
            throw new DataIntegrityViolationException("You already uploaded this score");
        }
    }

    private void fillMissingMetadata(Score score, ProcessedScore processed) {
        if (!StringUtils.hasText(score.getTitle())) {
            score.setTitle(processed.title() != null ? processed.title() : DEFAULT_TITLE);
        }
        if (!StringUtils.hasText(score.getComposer())) {
            score.setComposer(processed.composer());
        }
    }

    private String toMxlFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return DEFAULT_FILE_NAME;
        }
        int dot = fileName.lastIndexOf('.');
        return (dot > 0 ? fileName.substring(0, dot) : fileName) + ".mxl";
    }
}
