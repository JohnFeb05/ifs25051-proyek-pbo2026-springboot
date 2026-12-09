package org.delcom.ifs25051springbootscicard.domain.repository;

import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import java.util.List;
import java.util.Optional;

public interface FlashcardRepository {
    Flashcard save(Flashcard flashcard);
    Optional<Flashcard> findById(String id);
    List<Flashcard> findByDeckId(String deckId);
    void deleteById(String id);
    void deleteByDeckId(String deckId);
    int countByDeckId(String deckId);
}
