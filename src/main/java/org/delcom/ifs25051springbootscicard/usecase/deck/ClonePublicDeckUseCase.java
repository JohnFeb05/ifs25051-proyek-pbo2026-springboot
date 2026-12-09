package org.delcom.ifs25051springbootscicard.usecase.deck;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import java.time.LocalDateTime;
import java.util.UUID;

public class ClonePublicDeckUseCase {
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    public ClonePublicDeckUseCase(DeckRepository decks, FlashcardRepository cards) {
        this.decks = decks; this.cards = cards;
    }
    public Deck execute(String userId, String sourceId) {
        Deck source = decks.findById(sourceId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!source.isPublic() || source.userId().equals(userId)) {
            throw new IllegalArgumentException("Deck ini tidak dapat disalin.");
        }
        LocalDateTime now = LocalDateTime.now();
        Deck copy = decks.save(new Deck(UUID.randomUUID().toString(), userId, source.title() + " (Salinan)",
                source.subject(), source.description(), false, now, now));
        cards.findByDeckId(source.id()).forEach(card -> cards.save(Flashcard.create(copy.id(),
                card.frontText(), card.backText(), card.hint(), card.imagePath(), card.difficultyLevel())));
        return copy;
    }
}
