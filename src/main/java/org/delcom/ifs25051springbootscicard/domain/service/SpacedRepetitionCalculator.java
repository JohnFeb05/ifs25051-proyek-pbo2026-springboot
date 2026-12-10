package org.delcom.ifs25051springbootscicard.domain.service;

import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import org.delcom.ifs25051springbootscicard.domain.enums.ReviewRating;
import java.time.LocalDateTime;
import java.util.UUID;

public final class SpacedRepetitionCalculator {
    public StudyProgress review(StudyProgress current, String userId, String flashcardId,
                                ReviewRating rating, LocalDateTime now) {
        int box = current == null ? 1 : current.boxLevel();
        int count = current == null ? 0 : current.reviewCount();
        int nextBox = switch (rating) {
            case AGAIN -> 1;
            case HARD -> Math.min(5, box + 1);
            case EASY -> Math.min(5, box + 2);
        };
        LocalDateTime due = switch (rating) {
            case AGAIN -> now.plusMinutes(10);
            case HARD -> now.plusDays(1);
            case EASY -> now.plusDays(3L + Math.min(box, 4));
        };
        return new StudyProgress(current == null ? UUID.randomUUID().toString() : current.id(),
                userId, flashcardId, nextBox, due, now, count + 1);
    }
}
