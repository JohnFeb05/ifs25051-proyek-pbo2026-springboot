package org.delcom.ifs25051springbootscicard.usecase.study;

import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.StudyProgressRepository;
import java.time.LocalDateTime;

public class GetStudySummaryUseCase {
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    private final StudyProgressRepository progress;
    public GetStudySummaryUseCase(DeckRepository decks, FlashcardRepository cards, StudyProgressRepository progress) {
        this.decks = decks; this.cards = cards; this.progress = progress;
    }
    public Summary execute(String userId) {
        int due = progress.findDueByUserId(userId, LocalDateTime.now()).size();
        int total = decks.findByUserId(userId, null, null).stream().mapToInt(deck -> cards.countByDeckId(deck.id())).sum();
        return new Summary(due, progress.countMasteredByUserId(userId), decks.countByUserId(userId), total);
    }
    public record Summary(int dueToday, int mastered, int deckCount, int cardCount) {}
}
