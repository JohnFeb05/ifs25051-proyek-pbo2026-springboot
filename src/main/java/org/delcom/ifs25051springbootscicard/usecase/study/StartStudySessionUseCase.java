package org.delcom.ifs25051springbootscicard.usecase.study;

import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.StudyProgress;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.StudyProgressRepository;
import java.time.LocalDateTime;
import java.util.List;

public class StartStudySessionUseCase {
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    private final StudyProgressRepository progress;
    public StartStudySessionUseCase(DeckRepository decks, FlashcardRepository cards, StudyProgressRepository progress) {
        this.decks = decks; this.cards = cards; this.progress = progress;
    }
    public List<Flashcard> due(String userId, String deckId) {
        Deck deck = decks.findById(deckId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.isPublic() && !deck.userId().equals(userId)) throw new IllegalArgumentException("Deck bukan milik Anda.");
        List<StudyProgress> due = progress.findDueByUserId(userId, LocalDateTime.now());
        var dueIds = due.stream().map(StudyProgress::flashcardId).collect(java.util.stream.Collectors.toSet());
        return cards.findByDeckId(deckId).stream().filter(card ->
                progress.findByUserAndFlashcard(userId, card.id()).isEmpty() || dueIds.contains(card.id())).toList();
    }
}
