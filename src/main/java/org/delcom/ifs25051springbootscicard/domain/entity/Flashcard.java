package org.delcom.ifs25051springbootscicard.domain.entity;

import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import java.time.LocalDateTime;

public record Flashcard(String id, String deckId, String frontText, String backText, String hint,
                        String imagePath, DifficultyLevel difficultyLevel,
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static Flashcard create(String deckId, String front, String back, String hint,
                                   String image, DifficultyLevel difficulty) {
        LocalDateTime now = LocalDateTime.now();
        return new Flashcard(java.util.UUID.randomUUID().toString(), deckId, front, back, hint,
                image, difficulty, now, now);
    }
}
