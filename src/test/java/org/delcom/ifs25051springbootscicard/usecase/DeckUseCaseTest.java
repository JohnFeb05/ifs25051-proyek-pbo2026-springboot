package org.delcom.ifs25051springbootscicard.usecase;

import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.*;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.usecase.deck.ClonePublicDeckUseCase;
import org.delcom.ifs25051springbootscicard.usecase.deck.CreateDeckUseCase;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeckUseCaseTest {
    @Test void cloningPublicDeckCopiesCardsAsPrivateDeck() {
        var decks = new InMemoryDeckRepository();
        var cards = new InMemoryFlashcardRepository();
        var create = new CreateDeckUseCase(decks);
        var source = create.execute("owner", "Fisika", ScienceSubject.FISIKA, "Mekanika", true);
        cards.save(Flashcard.create(source.id(), "Gaya?", "F=ma", "Newton", null, DifficultyLevel.EASY));

        var clone = new ClonePublicDeckUseCase(decks, cards).execute("learner", source.id());
        assertFalse(clone.isPublic());
        assertEquals("learner", clone.userId());
        assertEquals(1, cards.findByDeckId(clone.id()).size());
        assertThrows(IllegalArgumentException.class,
                () -> new ClonePublicDeckUseCase(decks, cards).execute("learner", "missing"));
        assertThrows(IllegalArgumentException.class,
                () -> new ClonePublicDeckUseCase(decks, cards).execute("owner", source.id()));
        var privateSource = create.execute("owner", "Private", ScienceSubject.FISIKA, "", false);
        assertThrows(IllegalArgumentException.class,
                () -> new ClonePublicDeckUseCase(decks, cards).execute("learner", privateSource.id()));
    }
}
