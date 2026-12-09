package org.delcom.ifs25051springbootscicard.usecase.deck;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;

public class UpdateDeckUseCase {
    private final DeckRepository decks;
    public UpdateDeckUseCase(DeckRepository decks) { this.decks = decks; }
    public Deck execute(String userId, String deckId, String title, ScienceSubject subject, String description, boolean isPublic) {
        Deck deck = owned(userId, deckId);
        if (title == null || title.isBlank() || subject == null) throw new IllegalArgumentException("Judul dan bidang sains wajib diisi.");
        return decks.save(deck.withDetails(title.trim(), subject, description, isPublic));
    }
    private Deck owned(String userId, String deckId) {
        Deck deck = decks.findById(deckId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.userId().equals(userId)) throw new IllegalArgumentException("Deck bukan milik Anda.");
        return deck;
    }
}
