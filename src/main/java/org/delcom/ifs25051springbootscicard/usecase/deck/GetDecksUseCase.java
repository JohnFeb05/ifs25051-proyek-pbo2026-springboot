package org.delcom.ifs25051springbootscicard.usecase.deck;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import java.util.List;

public class GetDecksUseCase {
    private final DeckRepository decks;
    public GetDecksUseCase(DeckRepository decks) { this.decks = decks; }
    public List<Deck> byUser(String userId, ScienceSubject subject, String query) {
        return decks.findByUserId(userId, subject, query);
    }
    public List<Deck> publicDecks() { return decks.findPublicDecks(); }
    public List<Deck> allPublicDecks() { return decks.findAllPublicDecks(); }
}
