package org.delcom.ifs25051springbootscicard.domain.entity;

import java.time.LocalDateTime;

public record StudyProgress(String id, String userId, String flashcardId, int boxLevel,
                            LocalDateTime nextReviewAt, LocalDateTime lastReviewedAt, int reviewCount) {
}
