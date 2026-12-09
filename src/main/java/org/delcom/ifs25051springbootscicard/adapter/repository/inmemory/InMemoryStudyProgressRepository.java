package org.delcom.ifs25051springbootscicard.adapter.repository.inmemory;

import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import org.delcom.ifs25051springbootscicard.domain.repository.StudyProgressRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryStudyProgressRepository implements StudyProgressRepository {
    private final ConcurrentHashMap<String, StudyProgress> data = new ConcurrentHashMap<>();
    public StudyProgress save(StudyProgress progress) { data.put(key(progress.userId(), progress.flashcardId()), progress); return progress; }
    public Optional<StudyProgress> findByUserAndFlashcard(String userId, String flashcardId) { return Optional.ofNullable(data.get(key(userId, flashcardId))); }
    public List<StudyProgress> findByUserId(String userId) { return data.values().stream().filter(p -> p.userId().equals(userId)).toList(); }
    public List<StudyProgress> findDueByUserId(String userId, LocalDateTime at) { return findByUserId(userId).stream().filter(p -> !p.nextReviewAt().isAfter(at)).toList(); }
    public int countMasteredByUserId(String userId) { return (int) findByUserId(userId).stream().filter(p -> p.boxLevel() >= 4).count(); }
    private static String key(String userId, String cardId) { return userId + ":" + cardId; }
}
