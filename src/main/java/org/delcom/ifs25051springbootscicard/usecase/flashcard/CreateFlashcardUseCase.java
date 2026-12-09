package org.delcom.ifs25051springbootscicard.usecase.flashcard;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;

public class CreateFlashcardUseCase {
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    public CreateFlashcardUseCase(DeckRepository decks, FlashcardRepository cards) { this.decks = decks; this.cards = cards; }
    public Flashcard execute(String userId, String deckId, String front, String back, String hint, String image, DifficultyLevel level) {
        Deck deck = decks.findById(deckId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.userId().equals(userId)) throw new IllegalArgumentException("Deck bukan milik Anda.");
        if (front == null || front.isBlank() || back == null || back.isBlank() || level == null) throw new IllegalArgumentException("Sisi depan, belakang, dan tingkat kesulitan wajib diisi.");
        return cards.save(Flashcard.create(deckId, front.trim(), back.trim(), hint, image, level));
    }
}
