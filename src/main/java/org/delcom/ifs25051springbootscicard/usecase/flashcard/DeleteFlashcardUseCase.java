package org.delcom.ifs25051springbootscicard.usecase.flashcard;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;

public class DeleteFlashcardUseCase {
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    public DeleteFlashcardUseCase(DeckRepository decks, FlashcardRepository cards) { this.decks = decks; this.cards = cards; }
    public void execute(String userId, String cardId) {
        Flashcard card = cards.findById(cardId).orElseThrow(() -> new IllegalArgumentException("Flashcard tidak ditemukan."));
        Deck deck = decks.findById(card.deckId()).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.userId().equals(userId)) throw new IllegalArgumentException("Flashcard bukan milik Anda.");
        cards.deleteById(cardId);
    }
}
