package org.delcom.ifs25051springbootscicard.usecase.deck;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import java.time.LocalDateTime;
import java.util.UUID;

public class CreateDeckUseCase {
    private final DeckRepository decks;
    public CreateDeckUseCase(DeckRepository decks) { this.decks = decks; }
    public Deck execute(String userId, String title, ScienceSubject subject, String description, boolean isPublic) {
        if (title == null || title.isBlank() || subject == null) throw new IllegalArgumentException("Judul dan bidang sains wajib diisi.");
        LocalDateTime now = LocalDateTime.now();
        return decks.save(new Deck(UUID.randomUUID().toString(), userId, title.trim(), subject, description,
                isPublic, now, now));
    }
}
