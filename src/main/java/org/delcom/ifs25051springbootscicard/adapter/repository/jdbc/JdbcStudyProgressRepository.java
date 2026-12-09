package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import org.delcom.ifs25051springbootscicard.domain.repository.StudyProgressRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcStudyProgressRepository implements StudyProgressRepository {
    private static final RowMapper<StudyProgress> MAPPER = (rs, row) -> {
        Timestamp lastReviewed = rs.getTimestamp("last_reviewed_at");
        return new StudyProgress(rs.getString("id"), rs.getString("user_id"), rs.getString("flashcard_id"),
                rs.getInt("box_level"), rs.getTimestamp("next_review_at").toLocalDateTime(),
                lastReviewed == null ? null : lastReviewed.toLocalDateTime(), rs.getInt("review_count"));
    };
    private final JdbcTemplate jdbc;
    public JdbcStudyProgressRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public StudyProgress save(StudyProgress progress) {
        int updated = jdbc.update("UPDATE study_progress SET box_level=?,next_review_at=?,last_reviewed_at=?,review_count=? WHERE user_id=? AND flashcard_id=?",
                progress.boxLevel(), Timestamp.valueOf(progress.nextReviewAt()),
                progress.lastReviewedAt() == null ? null : Timestamp.valueOf(progress.lastReviewedAt()),
                progress.reviewCount(), progress.userId(), progress.flashcardId());
        if (updated == 0) jdbc.update("INSERT INTO study_progress (id,user_id,flashcard_id,box_level,next_review_at,last_reviewed_at,review_count) VALUES (?,?,?,?,?,?,?)",
                progress.id(), progress.userId(), progress.flashcardId(), progress.boxLevel(),
                Timestamp.valueOf(progress.nextReviewAt()), progress.lastReviewedAt() == null ? null : Timestamp.valueOf(progress.lastReviewedAt()),
                progress.reviewCount());
        return progress;
    }

    public Optional<StudyProgress> findByUserAndFlashcard(String userId, String flashcardId) {
        return jdbc.query("SELECT * FROM study_progress WHERE user_id=? AND flashcard_id=?", MAPPER, userId, flashcardId).stream().findFirst();
    }
    public List<StudyProgress> findByUserId(String userId) { return jdbc.query("SELECT * FROM study_progress WHERE user_id=?", MAPPER, userId); }
    public List<StudyProgress> findDueByUserId(String userId, LocalDateTime at) {
        return jdbc.query("SELECT * FROM study_progress WHERE user_id=? AND next_review_at<=?", MAPPER, userId, Timestamp.valueOf(at));
    }
    public int countMasteredByUserId(String userId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM study_progress WHERE user_id=? AND box_level>=4", Integer.class, userId);
    }
}
