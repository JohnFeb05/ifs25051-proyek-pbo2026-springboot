package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JdbcStudyProgressRepositoryTest extends JdbcRepositoryTestSupport {
    @Test void savesAndUpdatesUniqueUserCardProgress() {
        insertUser("user-1");
        LocalDateTime now = LocalDateTime.now();
        String deckId = UUID.randomUUID().toString();
        new JdbcDeckRepository(jdbc).save(new Deck(deckId, "user-1", "Astronomi",
                ScienceSubject.ASTRONOMI, "", false, now, now));
        Flashcard card = new JdbcFlashcardRepository(jdbc).save(
                Flashcard.create(deckId, "Bintang?", "Plasma", "", null, DifficultyLevel.MEDIUM));
        var repository = new JdbcStudyProgressRepository(jdbc);
        StudyProgress first = new StudyProgress(UUID.randomUUID().toString(), "user-1", card.id(), 2,
                now.plusDays(1), now, 1);
        repository.save(first);
        repository.save(new StudyProgress(UUID.randomUUID().toString(), "user-1", card.id(), 4,
                now.plusDays(3), now.plusDays(1), 2));
        assertEquals(4, repository.findByUserAndFlashcard("user-1", card.id()).orElseThrow().boxLevel());
        assertTrue(repository.findByUserAndFlashcard("user-1", "missing").isEmpty());
        assertEquals(1, repository.findByUserId("user-1").size());
        assertEquals(0, repository.findDueByUserId("user-1", now.plusDays(2)).size());
        assertEquals(1, repository.countMasteredByUserId("user-1"));

        String secondCardId = UUID.randomUUID().toString();
        new JdbcFlashcardRepository(jdbc).save(
                new Flashcard(secondCardId, deckId, "Planet?", "Benda langit", "", null,
                        DifficultyLevel.EASY, now, now));
        repository.save(new StudyProgress(UUID.randomUUID().toString(), "user-1", secondCardId, 1,
                now.plusDays(1), null, 0));
        assertNull(repository.findByUserAndFlashcard("user-1", secondCardId).orElseThrow().lastReviewedAt());
        assertEquals(2, repository.findByUserId("user-1").size());
        assertEquals(0, repository.countMasteredByUserId("another-user"));
    }
}
