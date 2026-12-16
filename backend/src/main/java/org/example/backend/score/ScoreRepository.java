package org.example.backend.score;

import org.example.backend.score.model.Score;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    Page<Score> findAllByOwnerId(Long ownerId, Pageable pageable);

    boolean existsByOwnerIdAndChecksum(Long ownerId, String checksum);

    boolean existsByOwnerIdAndChecksumAndIdNot(Long ownerId, String checksum, Long id);
}
