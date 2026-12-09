package org.delcom.ifs25051springbootscicard.adapter.repository.inmemory;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoriesTest {
    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 1, 1, 10, 0);

    @Test
    void userRepositorySupportsLookupsOrderingAndStudyStreaks() {
        var users = new InMemoryUserRepository();
        var later = user("later", "Second", "second@example.test", "second", CREATED.plusDays(1));
        var earlier = user("earlier", "First", "first@example.test", "first", CREATED);
        var noEmail = user("no-email", "No Email", null, null, CREATED.plusDays(2));
        users.save(later);
        users.save(earlier);
        users.save(noEmail);

        assertEquals(earlier, users.findById("earlier").orElseThrow());
        assertTrue(users.findById("missing").isEmpty());
        assertEquals(earlier, users.findByEmail("FIRST@example.test").orElseThrow());
        assertTrue(users.findByEmail("missing@example.test").isEmpty());
        assertTrue(users.findByEmail(null).isEmpty());
        assertEquals(later, users.findByUsername("SECOND").orElseThrow());
        assertTrue(users.findByUsername("missing").isEmpty());
        assertTrue(users.findByUsername(null).isEmpty());
        assertEquals(java.util.List.of(earlier, later, noEmail), users.findAll());

        var firstDay = LocalDate.of(2026, 1, 10);
        assertEquals(1, users.recordStudyDay("earlier", firstDay).streakDays());
        assertEquals(1, users.recordStudyDay("earlier", firstDay).streakDays());
        assertEquals(2, users.recordStudyDay("earlier", firstDay.plusDays(1)).streakDays());
        assertEquals(1, users.recordStudyDay("earlier", firstDay.plusDays(4)).streakDays());
        assertThrows(IllegalArgumentException.class, () -> users.recordStudyDay("missing", firstDay));
    }

    @Test
    void deckRepositoryFiltersAndCountsDecks() {
        var decks = new InMemoryDeckRepository();
        var publicDeck = deck("public", "owner", "Physics Basics", ScienceSubject.FISIKA, true);
        var privateDeck = deck("private", "owner", "Chemistry", ScienceSubject.KIMIA, false);
        var otherUserDeck = deck("other", "other-user", "Physics Advanced", ScienceSubject.FISIKA, true);
        decks.save(publicDeck);
        decks.save(privateDeck);
        decks.save(otherUserDeck);

        assertEquals(publicDeck, decks.findById("public").orElseThrow());
        assertTrue(decks.findById("missing").isEmpty());
        assertEquals(java.util.List.of(publicDeck), decks.findByUserId("owner", ScienceSubject.FISIKA, "physics"));
        var ownerDecks = decks.findByUserId("owner", null, null);
        assertEquals(2, ownerDecks.size());
        assertTrue(ownerDecks.containsAll(java.util.List.of(publicDeck, privateDeck)));
        assertEquals(2, decks.findPublicDecks().size());
        assertEquals(decks.findPublicDecks(), decks.findAllPublicDecks());
        assertEquals(2, decks.countByUserId("owner"));

        decks.deleteById("public");
        decks.deleteById("missing");
        assertTrue(decks.findById("public").isEmpty());
        assertEquals(1, decks.countByUserId("owner"));
    }

    @Test
    void flashcardRepositoryFindsAndDeletesCardsByDeck() {
        var cards = new InMemoryFlashcardRepository();
        var first = Flashcard.create("deck-1", "front", "back", "", null, DifficultyLevel.EASY);
        var second = Flashcard.create("deck-1", "front 2", "back 2", "", null, DifficultyLevel.HARD);
        var otherDeck = Flashcard.create("deck-2", "front", "back", "", null, DifficultyLevel.MEDIUM);
        cards.save(first);
        cards.save(second);
        cards.save(otherDeck);

        assertEquals(first, cards.findById(first.id()).orElseThrow());
        assertTrue(cards.findById("missing").isEmpty());
        assertEquals(2, cards.countByDeckId("deck-1"));
        assertEquals(2, cards.findByDeckId("deck-1").size());
        cards.deleteById(first.id());
        cards.deleteById("missing");
        cards.deleteByDeckId("deck-1");
        assertTrue(cards.findByDeckId("deck-1").isEmpty());
        assertEquals(1, cards.countByDeckId("deck-2"));
    }

    @Test
    void studyProgressRepositoryFiltersDueAndMasteredReviews() {
        var progress = new InMemoryStudyProgressRepository();
        var now = LocalDateTime.of(2026, 1, 1, 12, 0);
        var due = new StudyProgress("1", "user", "due", 4, now, now.minusDays(1), 4);
        var future = new StudyProgress("2", "user", "future", 2, now.plusDays(1), now, 2);
        var otherUser = new StudyProgress("3", "other", "other", 5, now.minusDays(1), now, 5);
        progress.save(due);
        progress.save(future);
        progress.save(otherUser);

        assertEquals(due, progress.findByUserAndFlashcard("user", "due").orElseThrow());
        assertTrue(progress.findByUserAndFlashcard("user", "missing").isEmpty());
        assertEquals(2, progress.findByUserId("user").size());
        assertEquals(java.util.List.of(due), progress.findDueByUserId("user", now));
        assertEquals(1, progress.countMasteredByUserId("user"));
    }

    private static User user(String id, String name, String email, String username, LocalDateTime created) {
        return new User(id, name, email, username, "hash", Role.USER, null, 0, null, created);
    }

    private static Deck deck(String id, String userId, String title, ScienceSubject subject, boolean isPublic) {
        return new Deck(id, userId, title, subject, "", isPublic, CREATED, CREATED);
    }
}
