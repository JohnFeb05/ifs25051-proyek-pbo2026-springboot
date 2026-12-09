package org.delcom.ifs25051springbootscicard.domain.repository;

import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface StudyProgressRepository {
    StudyProgress save(StudyProgress progress);
    Optional<StudyProgress> findByUserAndFlashcard(String userId, String flashcardId);
    List<StudyProgress> findByUserId(String userId);
    List<StudyProgress> findDueByUserId(String userId, LocalDateTime at);
    int countMasteredByUserId(String userId);
}
