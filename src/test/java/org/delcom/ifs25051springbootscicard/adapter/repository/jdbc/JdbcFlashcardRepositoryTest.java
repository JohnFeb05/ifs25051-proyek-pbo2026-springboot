package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JdbcFlashcardRepositoryTest extends JdbcRepositoryTestSupport {
    @Test void savesListsAndDeletesCardsByDeckCascade() {
        insertUser("user-1");
        LocalDateTime now = LocalDateTime.now();
        String deckId = UUID.randomUUID().toString();
        new JdbcDeckRepository(jdbc).save(new Deck(deckId, "user-1", "Biologi",
                ScienceSubject.BIOLOGI, "", false, now, now));
        var repository = new JdbcFlashcardRepository(jdbc);
        Flashcard card = Flashcard.create(deckId, "DNA?", "Materi genetik", "", null, DifficultyLevel.EASY);
        repository.save(card);
        assertEquals(1, repository.countByDeckId(deckId));
        Flashcard saved = repository.findById(card.id()).orElseThrow();
        assertEquals(card.id(), saved.id());
        assertEquals(card.frontText(), saved.frontText());
        assertEquals(card.backText(), saved.backText());
        assertEquals(card.difficultyLevel(), saved.difficultyLevel());
        assertTrue(repository.findById("missing").isEmpty());
        Flashcard updated = new Flashcard(card.id(), deckId, "DNA?", "Updated", "hint", null,
                DifficultyLevel.HARD, card.createdAt().withNano(0), now.plusMinutes(1).withNano(0));
        assertEquals(updated, repository.save(updated));
        assertEquals(updated, repository.findByDeckId(deckId).get(0));
        repository.deleteById(updated.id());
        repository.deleteById("missing");
        assertEquals(0, repository.countByDeckId(deckId));
        repository.save(updated);
        repository.deleteByDeckId(deckId);
        assertTrue(repository.findByDeckId(deckId).isEmpty());
    }
}
