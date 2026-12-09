package org.delcom.ifs25051springbootscicard.usecase;

import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryStudyProgressRepository;
import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryUserRepository;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.ReviewRating;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.domain.service.SpacedRepetitionCalculator;
import org.delcom.ifs25051springbootscicard.usecase.study.SubmitReviewUseCase;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class StudyUseCaseTest {
    @Test void ratingsSetLeitnerBoxAndNextReviewTime() {
        var calculator = new SpacedRepetitionCalculator();
        var now = LocalDateTime.of(2026, 12, 8, 10, 0);
        var again = calculator.review(null, "user", "card", ReviewRating.AGAIN, now);
        assertEquals(1, again.boxLevel());
        assertEquals(now.plusMinutes(10), again.nextReviewAt());
        var easy = calculator.review(again, "user", "card", ReviewRating.EASY, now);
        assertEquals(3, easy.boxLevel());
        assertEquals(now.plusDays(4), easy.nextReviewAt());

        var repository = new InMemoryStudyProgressRepository();
        var users = new InMemoryUserRepository();
        users.save(new User("user", "User", "user@example.test", null, "hash", Role.USER, null, 0, null, now));
        var submit = new SubmitReviewUseCase(repository, users, calculator);
        submit.execute("user", "card-2", ReviewRating.HARD);
        assertEquals(2, repository.findByUserAndFlashcard("user", "card-2").orElseThrow().boxLevel());
        assertEquals(1, users.findById("user").orElseThrow().streakDays());
        submit.execute("user", "card-2", ReviewRating.HARD);
        assertEquals(1, users.findById("user").orElseThrow().streakDays());
    }
}
