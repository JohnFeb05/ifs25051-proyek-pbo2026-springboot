package org.delcom.ifs25051springbootscicard.usecase;

import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryDeckRepository;
import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryFlashcardRepository;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.usecase.deck.CreateDeckUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.CreateFlashcardUseCase;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FlashcardUseCaseTest {
    @Test void createsCardOnlyForDeckOwnerAndRequiresBothSides() {
        var deckRepository = new InMemoryDeckRepository();
        var cardRepository = new InMemoryFlashcardRepository();
        var deck = new CreateDeckUseCase(deckRepository)
                .execute("owner", "Kimia", ScienceSubject.KIMIA, "", false);
        var create = new CreateFlashcardUseCase(deckRepository, cardRepository);
        assertNotNull(create.execute("owner", deck.id(), "Atom", "Unit materi", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> create.execute("intruder", deck.id(), "Atom", "Unit materi", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> create.execute("owner", deck.id(), " ", "Unit materi", "", null, DifficultyLevel.EASY));
    }
}
