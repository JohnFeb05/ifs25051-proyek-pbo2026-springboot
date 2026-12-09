package org.delcom.ifs25051springbootscicard.domain.entity;

import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import java.time.LocalDateTime;

public record Deck(String id, String userId, String title, ScienceSubject subject, String description,
                   boolean isPublic, LocalDateTime createdAt, LocalDateTime updatedAt) {
    public Deck withDetails(String newTitle, ScienceSubject newSubject, String newDescription, boolean publicDeck) {
        return new Deck(id, userId, newTitle, newSubject, newDescription, publicDeck, createdAt, LocalDateTime.now());
    }
}
