package org.delcom.ifs25051springbootscicard.adapter.repository.inmemory;

import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryFlashcardRepository implements FlashcardRepository {
    private final ConcurrentHashMap<String, Flashcard> data = new ConcurrentHashMap<>();
    public Flashcard save(Flashcard card) { data.put(card.id(), card); return card; }
    public Optional<Flashcard> findById(String id) { return Optional.ofNullable(data.get(id)); }
    public List<Flashcard> findByDeckId(String deckId) { return data.values().stream().filter(c -> c.deckId().equals(deckId)).toList(); }
    public void deleteById(String id) { data.remove(id); }
    public void deleteByDeckId(String deckId) { data.values().removeIf(c -> c.deckId().equals(deckId)); }
    public int countByDeckId(String deckId) { return findByDeckId(deckId).size(); }
}
