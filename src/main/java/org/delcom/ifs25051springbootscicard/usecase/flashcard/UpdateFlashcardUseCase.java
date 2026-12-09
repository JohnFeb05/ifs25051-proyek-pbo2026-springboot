package org.delcom.ifs25051springbootscicard.usecase.flashcard;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import java.time.LocalDateTime;

public class UpdateFlashcardUseCase {
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    public UpdateFlashcardUseCase(DeckRepository decks, FlashcardRepository cards) { this.decks = decks; this.cards = cards; }
    public Flashcard execute(String userId, String cardId, String front, String back, String hint, String image, DifficultyLevel level) {
        Flashcard old = cards.findById(cardId).orElseThrow(() -> new IllegalArgumentException("Flashcard tidak ditemukan."));
        Deck deck = decks.findById(old.deckId()).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.userId().equals(userId)) throw new IllegalArgumentException("Flashcard bukan milik Anda.");
        if (front == null || front.isBlank() || back == null || back.isBlank() || level == null) throw new IllegalArgumentException("Sisi depan, belakang, dan tingkat kesulitan wajib diisi.");
        return cards.save(new Flashcard(old.id(), old.deckId(), front.trim(), back.trim(), hint, image, level,
                old.createdAt(), LocalDateTime.now()));
    }
}
