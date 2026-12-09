package org.delcom.ifs25051springbootscicard.usecase.study;

import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GenerateQuizUseCase {
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    public GenerateQuizUseCase(DeckRepository decks, FlashcardRepository cards) { this.decks = decks; this.cards = cards; }
    public List<QuizQuestion> execute(String userId, String deckId) {
        Deck deck = decks.findById(deckId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.isPublic() && !deck.userId().equals(userId)) throw new IllegalArgumentException("Deck bukan milik Anda.");
        List<Flashcard> deckCards = new ArrayList<>(cards.findByDeckId(deckId));
        Collections.shuffle(deckCards);
        return deckCards.stream().map(card -> {
            List<String> options = new ArrayList<>();
            options.add(card.backText());
            deckCards.stream().filter(other -> !other.id().equals(card.id())).limit(3).map(Flashcard::backText).forEach(options::add);
            Collections.shuffle(options);
            return new QuizQuestion(card.id(), card.frontText(), card.backText(), List.copyOf(options));
        }).toList();
    }
    public record QuizQuestion(String flashcardId, String question, String correctAnswer, List<String> options) {}
}
