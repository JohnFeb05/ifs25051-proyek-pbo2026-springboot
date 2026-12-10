package org.delcom.ifs25051springbootscicard.usecase.flashcard;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import java.util.List;

public class GetFlashcardsUseCase {
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    public GetFlashcardsUseCase(DeckRepository decks, FlashcardRepository cards) { this.decks = decks; this.cards = cards; }
    public List<Flashcard> execute(String userId, String deckId) {
        Deck deck = decks.findById(deckId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.isPublic() && !deck.userId().equals(userId)) throw new IllegalArgumentException("Deck bukan milik Anda.");
        return cards.findByDeckId(deckId);
    }
}
