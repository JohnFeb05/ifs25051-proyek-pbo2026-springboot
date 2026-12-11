package org.delcom.ifs25051springbootscicard.usecase;

import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryDeckRepository;
import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryFlashcardRepository;
import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryStudyProgressRepository;
import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryUserRepository;
import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.enums.ReviewRating;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.gateway.FlashcardAiGenerator;
import org.delcom.ifs25051springbootscicard.domain.gateway.PasswordHasher;
import org.delcom.ifs25051springbootscicard.domain.service.SpacedRepetitionCalculator;
import org.delcom.ifs25051springbootscicard.usecase.admin.GetAllUsersUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.LoginUserUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.RegisterUserUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.SeedAdminUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.UpdateProfileUseCase;
import org.delcom.ifs25051springbootscicard.usecase.deck.CreateDeckUseCase;
import org.delcom.ifs25051springbootscicard.usecase.deck.DeleteDeckUseCase;
import org.delcom.ifs25051springbootscicard.usecase.deck.GetDecksUseCase;
import org.delcom.ifs25051springbootscicard.usecase.deck.UpdateDeckUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.CreateFlashcardUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.DeleteFlashcardUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.GenerateAiFlashcardsUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.GetFlashcardsUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.UpdateFlashcardUseCase;
import org.delcom.ifs25051springbootscicard.usecase.study.GenerateQuizUseCase;
import org.delcom.ifs25051springbootscicard.usecase.study.GetStudySummaryUseCase;
import org.delcom.ifs25051springbootscicard.usecase.study.StartStudySessionUseCase;
import org.delcom.ifs25051springbootscicard.usecase.study.SubmitReviewUseCase;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UseCaseCoverageTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Test
    void registrationValidationAndLoginRejectInvalidCredentials() {
        var users = new InMemoryUserRepository();
        var passwords = new StubPasswordHasher();
        var register = new RegisterUserUseCase(users, passwords);

        assertThrows(IllegalArgumentException.class, () -> register.execute(null, "12345678"));
        assertThrows(IllegalArgumentException.class, () -> register.execute("ab", "12345678"));
        assertThrows(IllegalArgumentException.class, () -> register.execute("valid-name", "short"));
        assertThrows(IllegalArgumentException.class, () -> register.execute("valid-name", null));
        var user = register.execute(" Valid.Name ", "password1");
        assertEquals("valid.name", user.username());
        assertEquals("hashed:password1", user.password());
        assertThrows(IllegalArgumentException.class,
                () -> new LoginUserUseCase(users, passwords).execute("missing", "password1"));
        assertThrows(IllegalArgumentException.class,
                () -> new LoginUserUseCase(users, passwords).execute(null, "password1"));
        assertThrows(IllegalArgumentException.class,
                () -> new LoginUserUseCase(users, passwords).execute("valid.name", "wrong-pass"));

        var loggedIn = new LoginUserUseCase(users, passwords).execute("valid.name", "password1");
        assertEquals("valid.name", loggedIn.username());
    }

    @Test
    void adminSeedingSynchronizesConfiguredPasswordWithoutReplacingExistingAdmin() {
        var users = new InMemoryUserRepository();
        var passwords = new StubPasswordHasher();
        var seed = new SeedAdminUseCase(users, passwords);

        seed.execute("Admin", "", "password");
        seed.execute("Admin", null, "password");
        seed.execute("Admin", "without-password", null);
        seed.execute("Admin", "admin", "");
        assertTrue(users.findAll().isEmpty());

        seed.execute(" ", "ROOT", "password");
        var admin = users.findByUsername("root").orElseThrow();
        assertEquals("Administrator", admin.name());
        assertEquals(Role.ADMIN, admin.role());
        seed.execute(null, "second-root", "password");
        assertEquals("Administrator", users.findByUsername("second-root").orElseThrow().name());
        seed.execute("Replacement", "root", "another");
        assertEquals(2, users.findAll().size());
        var root = users.findByUsername("root").orElseThrow();
        assertEquals("Administrator", root.name());
        assertEquals("hashed:another", root.password());
        assertThrows(IllegalArgumentException.class,
                () -> new LoginUserUseCase(users, passwords).execute("root", "password"));
        assertEquals(root.id(), new LoginUserUseCase(users, passwords).execute("root", "another").id());
    }

    @Test
    void profileUpdateValidatesUserAndPreservesOrStoresPhoto() {
        var users = new InMemoryUserRepository();
        User user = user("user", "Before", "/uploads/old.png");
        users.save(user);
        var update = new UpdateProfileUseCase(users, (input, filename) -> "/uploads/" + filename);

        assertEquals("/uploads/old.png", update.execute("user", " Updated ", null, null).photoPath());
        var photo = update.execute("user", "With photo", new ByteArrayInputStream(new byte[]{1}), "new.png");
        assertEquals("/uploads/new.png", photo.photoPath());
        assertThrows(IllegalArgumentException.class, () -> update.execute("missing", "Name", null, null));
        assertThrows(IllegalArgumentException.class, () -> update.execute("user", null, null, null));
        assertThrows(IllegalArgumentException.class, () -> update.execute("user", " ", null, null));
    }

    @Test
    void adminSummaryCountsDecksForEachUser() {
        var users = new InMemoryUserRepository();
        var decks = new InMemoryDeckRepository();
        users.save(user("user", "User", null));
        decks.save(deck("deck-1", "user", "One", false));
        decks.save(deck("deck-2", "user", "Two", true));

        var summaries = new GetAllUsersUseCase(users, decks).execute();

        assertEquals(1, summaries.size());
        assertEquals(users.findById("user").orElseThrow(), summaries.get(0).user());
        assertEquals(2, summaries.get(0).deckCount());
    }

    @Test
    void deckUseCasesValidateOwnershipAndExposeListingOperations() {
        var decks = new InMemoryDeckRepository();
        var create = new CreateDeckUseCase(decks);
        assertThrows(IllegalArgumentException.class, () -> create.execute("owner", " ", ScienceSubject.FISIKA, "", false));
        assertThrows(IllegalArgumentException.class, () -> create.execute("owner", null, ScienceSubject.FISIKA, "", false));
        assertThrows(IllegalArgumentException.class, () -> create.execute("owner", "Deck", null, "", false));
        Deck deck = create.execute("owner", " Deck ", ScienceSubject.FISIKA, "description", false);
        Deck publicDeck = create.execute("other", "Public", ScienceSubject.KIMIA, "", true);
        var listing = new GetDecksUseCase(decks);
        assertEquals(List.of(deck), listing.byUser("owner", null, null));
        assertEquals(List.of(publicDeck), listing.publicDecks());
        assertEquals(listing.publicDecks(), listing.allPublicDecks());

        var update = new UpdateDeckUseCase(decks);
        assertThrows(IllegalArgumentException.class, () -> update.execute("owner", "missing", "Name", ScienceSubject.FISIKA, "", false));
        assertThrows(IllegalArgumentException.class, () -> update.execute("intruder", deck.id(), "Name", ScienceSubject.FISIKA, "", false));
        assertThrows(IllegalArgumentException.class, () -> update.execute("owner", deck.id(), "", ScienceSubject.FISIKA, "", false));
        assertThrows(IllegalArgumentException.class, () -> update.execute("owner", deck.id(), null, ScienceSubject.FISIKA, "", false));
        assertThrows(IllegalArgumentException.class, () -> update.execute("owner", deck.id(), "Name", null, "", false));
        Deck updated = update.execute("owner", deck.id(), " Updated ", ScienceSubject.KIMIA, "new", true);
        assertEquals("Updated", updated.title());
        assertTrue(updated.isPublic());

        var delete = new DeleteDeckUseCase(decks);
        assertThrows(IllegalArgumentException.class, () -> delete.execute("owner", "missing"));
        assertThrows(IllegalArgumentException.class, () -> delete.execute("intruder", deck.id()));
        delete.execute("owner", deck.id());
        assertTrue(decks.findById(deck.id()).isEmpty());
    }

    @Test
    void flashcardUseCasesEnforcePermissionsAndValidation() {
        var decks = new InMemoryDeckRepository();
        var cards = new InMemoryFlashcardRepository();
        var deck = deck("deck", "owner", "Deck", false);
        decks.save(deck);
        var create = new CreateFlashcardUseCase(decks, cards);
        assertThrows(IllegalArgumentException.class,
                () -> create.execute("owner", "missing", "front", "back", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> create.execute("intruder", "deck", "front", "back", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> create.execute("owner", "deck", null, "back", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> create.execute("owner", "deck", "front", null, "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> create.execute("owner", "deck", "front", "back", "", null, null));
        assertThrows(IllegalArgumentException.class,
                () -> create.execute("owner", "deck", "front", " ", "", null, DifficultyLevel.EASY));
        Flashcard card = create.execute("owner", "deck", " front ", " back ", "", null, DifficultyLevel.EASY);

        var get = new GetFlashcardsUseCase(decks, cards);
        assertEquals(List.of(card), get.execute("owner", "deck"));
        assertThrows(IllegalArgumentException.class, () -> get.execute("intruder", "deck"));
        decks.save(deck("public", "someone", "Public", true));
        assertTrue(get.execute("visitor", "public").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> get.execute("owner", "missing"));

        var update = new UpdateFlashcardUseCase(decks, cards);
        assertThrows(IllegalArgumentException.class,
                () -> update.execute("owner", "missing", "front", "back", "", null, DifficultyLevel.EASY));
        Flashcard orphan = new Flashcard("orphan-update", "missing-deck", "front", "back", "", null,
                DifficultyLevel.EASY, NOW, NOW);
        cards.save(orphan);
        assertThrows(IllegalArgumentException.class,
                () -> update.execute("owner", orphan.id(), "front", "back", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> update.execute("owner", card.id(), "front", "back", "", null, null));
        assertThrows(IllegalArgumentException.class,
                () -> update.execute("owner", card.id(), null, "back", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> update.execute("owner", card.id(), "front", null, "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> update.execute("owner", card.id(), " ", "back", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> update.execute("owner", card.id(), "front", " ", "", null, DifficultyLevel.EASY));
        assertThrows(IllegalArgumentException.class,
                () -> update.execute("intruder", card.id(), "front", "back", "", null, DifficultyLevel.EASY));
        Flashcard updated = update.execute("owner", card.id(), "new front", "new back", "hint", null, DifficultyLevel.HARD);
        assertEquals("new front", updated.frontText());
        assertEquals(card.createdAt(), updated.createdAt());

        var delete = new DeleteFlashcardUseCase(decks, cards);
        assertThrows(IllegalArgumentException.class, () -> delete.execute("owner", "missing"));
        Flashcard orphanForDelete = new Flashcard("orphan-delete", "missing-deck", "front", "back", "", null,
                DifficultyLevel.EASY, NOW, NOW);
        cards.save(orphanForDelete);
        assertThrows(IllegalArgumentException.class,
                () -> delete.execute("owner", orphanForDelete.id()));
        assertThrows(IllegalArgumentException.class, () -> delete.execute("intruder", card.id()));
        delete.execute("owner", card.id());
        assertTrue(cards.findById(card.id()).isEmpty());
    }

    @Test
    void aiGenerationValidatesPreviewAndSavesGeneratedCardsOnlyToOwnerDeck() {
        var decks = new InMemoryDeckRepository();
        var cards = new InMemoryFlashcardRepository();
        decks.save(deck("deck", "owner", "Deck", false));
        var generated = List.of(new FlashcardAiGenerator.GeneratedFlashcard(
                "front", "back", "hint", DifficultyLevel.MEDIUM));
        var useCase = new GenerateAiFlashcardsUseCase((material, count) -> generated, decks, cards);

        assertThrows(IllegalArgumentException.class, () -> useCase.preview(null, 1));
        assertThrows(IllegalArgumentException.class, () -> useCase.preview(" ", 1));
        assertThrows(IllegalArgumentException.class, () -> useCase.preview("material", 0));
        assertThrows(IllegalArgumentException.class, () -> useCase.preview("material", 31));
        assertEquals(generated, useCase.preview("material", 1));
        assertThrows(IllegalArgumentException.class, () -> useCase.save("owner", "missing", generated));
        assertThrows(IllegalArgumentException.class, () -> useCase.save("intruder", "deck", generated));
        var saved = useCase.save("owner", "deck", generated);
        assertEquals(1, saved.size());
        assertEquals("front", saved.get(0).frontText());
        assertNull(saved.get(0).imagePath());
    }

    @Test
    void studyUseCasesGenerateQuizFilterDueCardsAndSummarizeProgress() {
        var decks = new InMemoryDeckRepository();
        var cards = new InMemoryFlashcardRepository();
        var progress = new InMemoryStudyProgressRepository();
        Deck deck = deck("deck", "owner", "Deck", false);
        decks.save(deck);
        Flashcard first = Flashcard.create("deck", "Q1", "A1", "", null, DifficultyLevel.EASY);
        Flashcard second = Flashcard.create("deck", "Q2", "A2", "", null, DifficultyLevel.MEDIUM);
        Flashcard third = Flashcard.create("deck", "Q3", "A3", "", null, DifficultyLevel.HARD);
        cards.save(first);
        cards.save(second);
        cards.save(third);

        var quiz = new GenerateQuizUseCase(decks, cards);
        assertThrows(IllegalArgumentException.class, () -> quiz.execute("owner", "missing"));
        assertThrows(IllegalArgumentException.class, () -> quiz.execute("intruder", "deck"));
        decks.save(deck("public-deck", "other", "Public", true));
        assertTrue(quiz.execute("visitor", "public-deck").isEmpty());
        assertEquals(3, quiz.execute("owner", "deck").size());
        assertEquals(List.of(), new GenerateQuizUseCase(decks, new InMemoryFlashcardRepository())
                .execute("owner", "deck"));

        LocalDateTime dueAt = LocalDateTime.now().minusMinutes(1);
        progress.save(new StudyProgress("p1", "owner", first.id(), 2, dueAt, dueAt.minusDays(1), 1));
        progress.save(new StudyProgress("p2", "owner", second.id(), 2, LocalDateTime.now().plusDays(1), dueAt, 1));
        var study = new StartStudySessionUseCase(decks, cards, progress);
        assertThrows(IllegalArgumentException.class, () -> study.due("owner", "missing"));
        assertThrows(IllegalArgumentException.class, () -> study.due("intruder", "deck"));
        decks.save(deck("public-study-deck", "other", "Public", true));
        assertTrue(study.due("visitor", "public-study-deck").isEmpty());
        assertEquals(2, study.due("owner", "deck").size());

        var summary = new GetStudySummaryUseCase(decks, cards, progress).execute("owner");
        assertEquals(1, summary.dueToday());
        assertEquals(0, summary.mastered());
        assertEquals(1, summary.deckCount());
        assertEquals(3, summary.cardCount());
    }

    private static User user(String id, String name, String photo) {
        return new User(id, name, null, id, "hashed", Role.USER, photo, 0, null, NOW);
    }

    private static Deck deck(String id, String owner, String title, boolean isPublic) {
        return new Deck(id, owner, title, ScienceSubject.FISIKA, "", isPublic, NOW, NOW);
    }

    private static final class StubPasswordHasher implements PasswordHasher {
        @Override
        public String hash(String rawPassword) {
            return "hashed:" + rawPassword;
        }

        @Override
        public boolean matches(String rawPassword, String hashedPassword) {
            return ("hashed:" + rawPassword).equals(hashedPassword);
        }
    }
}
