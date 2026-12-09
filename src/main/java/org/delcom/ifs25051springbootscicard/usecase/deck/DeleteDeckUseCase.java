package org.delcom.ifs25051springbootscicard.usecase.deck;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;

public class DeleteDeckUseCase {
    private final DeckRepository decks;
    public DeleteDeckUseCase(DeckRepository decks) { this.decks = decks; }
    public void execute(String userId, String deckId) {
        Deck deck = decks.findById(deckId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.userId().equals(userId)) throw new IllegalArgumentException("Deck bukan milik Anda.");
        decks.deleteById(deckId);
    }
}
