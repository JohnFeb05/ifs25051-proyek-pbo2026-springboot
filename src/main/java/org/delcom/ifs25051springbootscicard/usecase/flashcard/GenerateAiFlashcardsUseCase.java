package org.delcom.ifs25051springbootscicard.usecase.flashcard;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.gateway.FlashcardAiGenerator;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import java.util.List;

public class GenerateAiFlashcardsUseCase {
    private final FlashcardAiGenerator generator;
    private final DeckRepository decks;
    private final FlashcardRepository cards;
    public GenerateAiFlashcardsUseCase(FlashcardAiGenerator generator, DeckRepository decks, FlashcardRepository cards) {
        this.generator = generator; this.decks = decks; this.cards = cards;
    }
    public List<FlashcardAiGenerator.GeneratedFlashcard> preview(String material, int count) {
        if (material == null || material.isBlank()) throw new IllegalArgumentException("Materi wajib diisi.");
        if (count < 1 || count > 30) throw new IllegalArgumentException("Jumlah kartu harus 1 sampai 30.");
        return generator.generate(material, count);
    }
    public List<Flashcard> save(String userId, String deckId, List<FlashcardAiGenerator.GeneratedFlashcard> generated) {
        Deck deck = decks.findById(deckId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
        if (!deck.userId().equals(userId)) throw new IllegalArgumentException("Deck bukan milik Anda.");
        return generated.stream().map(g -> cards.save(Flashcard.create(deckId, g.frontText(), g.backText(),
                g.hint(), null, g.difficultyLevel()))).toList();
    }
}
