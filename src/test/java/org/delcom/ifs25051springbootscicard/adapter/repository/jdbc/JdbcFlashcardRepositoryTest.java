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
        repository.save(Flashcard.create(deckId, "DNA?", "Materi genetik", "", null, DifficultyLevel.EASY));
        assertEquals(1, repository.countByDeckId(deckId));
        repository.deleteByDeckId(deckId);
        assertTrue(repository.findByDeckId(deckId).isEmpty());
    }
}
