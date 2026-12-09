package org.delcom.ifs25051springbootscicard.usecase.study;

import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import org.delcom.ifs25051springbootscicard.domain.enums.ReviewRating;
import org.delcom.ifs25051springbootscicard.domain.repository.StudyProgressRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import org.delcom.ifs25051springbootscicard.domain.service.SpacedRepetitionCalculator;
import java.time.LocalDateTime;
import java.time.LocalDate;

public class SubmitReviewUseCase {
    private final StudyProgressRepository progress;
    private final UserRepository users;
    private final SpacedRepetitionCalculator calculator;
    public SubmitReviewUseCase(StudyProgressRepository progress, UserRepository users, SpacedRepetitionCalculator calculator) {
        this.progress = progress; this.users = users; this.calculator = calculator;
    }
    public StudyProgress execute(String userId, String flashcardId, ReviewRating rating) {
        StudyProgress current = progress.findByUserAndFlashcard(userId, flashcardId).orElse(null);
        StudyProgress saved = progress.save(calculator.review(current, userId, flashcardId, rating, LocalDateTime.now()));
        users.recordStudyDay(userId, LocalDate.now());
        return saved;
    }
}
