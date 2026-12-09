package org.delcom.ifs25051springbootscicard.domain.repository;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import java.util.List;
import java.util.Optional;

public interface DeckRepository {
    Deck save(Deck deck);
    Optional<Deck> findById(String id);
    List<Deck> findByUserId(String userId, ScienceSubject subject, String query);
    List<Deck> findPublicDecks();
    List<Deck> findAllPublicDecks();
    void deleteById(String id);
    int countByUserId(String userId);
}
