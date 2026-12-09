package org.delcom.ifs25051springbootscicard.framework.config;

import org.delcom.ifs25051springbootscicard.adapter.ai.OpenAiFlashcardGenerator;
import org.delcom.ifs25051springbootscicard.adapter.repository.jdbc.*;
import org.delcom.ifs25051springbootscicard.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25051springbootscicard.adapter.storage.LocalFileStorage;
import org.delcom.ifs25051springbootscicard.domain.gateway.*;
import org.delcom.ifs25051springbootscicard.domain.repository.*;
import org.delcom.ifs25051springbootscicard.domain.service.SpacedRepetitionCalculator;
import org.delcom.ifs25051springbootscicard.usecase.admin.GetAllUsersUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.*;
import org.delcom.ifs25051springbootscicard.usecase.deck.*;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.*;
import org.delcom.ifs25051springbootscicard.usecase.study.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class AppConfig {
    @Bean public UserRepository userRepository(JdbcTemplate jdbc) { return new JdbcUserRepository(jdbc); }
    @Bean public DeckRepository deckRepository(JdbcTemplate jdbc) { return new JdbcDeckRepository(jdbc); }
    @Bean public FlashcardRepository flashcardRepository(JdbcTemplate jdbc) { return new JdbcFlashcardRepository(jdbc); }
    @Bean public StudyProgressRepository studyProgressRepository(JdbcTemplate jdbc) { return new JdbcStudyProgressRepository(jdbc); }
    @Bean public PasswordHasher passwordHasher() { return new BCryptPasswordHasher(); }
    @Bean public FileStorage fileStorage(@Value("${scicard.upload-dir:./uploads}") String directory) { return new LocalFileStorage(directory); }
    @Bean public FlashcardAiGenerator flashcardAiGenerator(
            @Value("${scicard.openai.api-key:}") String key,
            @Value("${scicard.openai.base-url:https://api.openai.com/v1}") String baseUrl,
            @Value("${scicard.openai.model:gpt-5.6-luna}") String model) {
        return new OpenAiFlashcardGenerator(key, baseUrl, model);
    }
    @Bean public SpacedRepetitionCalculator spacedRepetitionCalculator() { return new SpacedRepetitionCalculator(); }
    @Bean public RegisterUserUseCase registerUserUseCase(UserRepository users, PasswordHasher hasher) { return new RegisterUserUseCase(users, hasher); }
    @Bean public LoginUserUseCase loginUserUseCase(UserRepository users, PasswordHasher hasher) { return new LoginUserUseCase(users, hasher); }
    @Bean public SeedAdminUseCase seedAdminUseCase(UserRepository users, PasswordHasher hasher) { return new SeedAdminUseCase(users, hasher); }
    @Bean public UpdateProfileUseCase updateProfileUseCase(UserRepository users, FileStorage storage) { return new UpdateProfileUseCase(users, storage); }
    @Bean public CreateDeckUseCase createDeckUseCase(DeckRepository decks) { return new CreateDeckUseCase(decks); }
    @Bean public UpdateDeckUseCase updateDeckUseCase(DeckRepository decks) { return new UpdateDeckUseCase(decks); }
    @Bean public DeleteDeckUseCase deleteDeckUseCase(DeckRepository decks) { return new DeleteDeckUseCase(decks); }
    @Bean public GetDecksUseCase getDecksUseCase(DeckRepository decks) { return new GetDecksUseCase(decks); }
    @Bean public ClonePublicDeckUseCase clonePublicDeckUseCase(DeckRepository decks, FlashcardRepository cards) { return new ClonePublicDeckUseCase(decks, cards); }
    @Bean public CreateFlashcardUseCase createFlashcardUseCase(DeckRepository decks, FlashcardRepository cards) { return new CreateFlashcardUseCase(decks, cards); }
    @Bean public UpdateFlashcardUseCase updateFlashcardUseCase(DeckRepository decks, FlashcardRepository cards) { return new UpdateFlashcardUseCase(decks, cards); }
    @Bean public DeleteFlashcardUseCase deleteFlashcardUseCase(DeckRepository decks, FlashcardRepository cards) { return new DeleteFlashcardUseCase(decks, cards); }
    @Bean public GetFlashcardsUseCase getFlashcardsUseCase(DeckRepository decks, FlashcardRepository cards) { return new GetFlashcardsUseCase(decks, cards); }
    @Bean public GenerateAiFlashcardsUseCase generateAiFlashcardsUseCase(FlashcardAiGenerator ai, DeckRepository decks, FlashcardRepository cards) {
        return new GenerateAiFlashcardsUseCase(ai, decks, cards);
    }
    @Bean public StartStudySessionUseCase startStudySessionUseCase(DeckRepository decks, FlashcardRepository cards, StudyProgressRepository progress) {
        return new StartStudySessionUseCase(decks, cards, progress);
    }
    @Bean public SubmitReviewUseCase submitReviewUseCase(StudyProgressRepository progress, UserRepository users, SpacedRepetitionCalculator calculator) {
        return new SubmitReviewUseCase(progress, users, calculator);
    }
    @Bean public GenerateQuizUseCase generateQuizUseCase(DeckRepository decks, FlashcardRepository cards) { return new GenerateQuizUseCase(decks, cards); }
    @Bean public GetStudySummaryUseCase getStudySummaryUseCase(DeckRepository decks, FlashcardRepository cards, StudyProgressRepository progress) {
        return new GetStudySummaryUseCase(decks, cards, progress);
    }
    @Bean public GetAllUsersUseCase getAllUsersUseCase(UserRepository users, DeckRepository decks) { return new GetAllUsersUseCase(users, decks); }
}
