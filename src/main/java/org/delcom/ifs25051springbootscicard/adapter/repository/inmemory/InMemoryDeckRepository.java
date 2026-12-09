package org.delcom.ifs25051springbootscicard.adapter.repository.inmemory;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryDeckRepository implements DeckRepository {
    private final ConcurrentHashMap<String, Deck> data = new ConcurrentHashMap<>();
    public Deck save(Deck deck) { data.put(deck.id(), deck); return deck; }
    public Optional<Deck> findById(String id) { return Optional.ofNullable(data.get(id)); }
    public List<Deck> findByUserId(String userId, ScienceSubject subject, String query) {
        String term = query == null ? "" : query.toLowerCase();
        return data.values().stream().filter(d -> d.userId().equals(userId))
                .filter(d -> subject == null || d.subject() == subject)
                .filter(d -> d.title().toLowerCase().contains(term)).toList();
    }
    public List<Deck> findPublicDecks() { return findAllPublicDecks(); }
    public List<Deck> findAllPublicDecks() { return data.values().stream().filter(Deck::isPublic).toList(); }
    public void deleteById(String id) { data.remove(id); }
    public int countByUserId(String userId) { return (int) data.values().stream().filter(d -> d.userId().equals(userId)).count(); }
}
