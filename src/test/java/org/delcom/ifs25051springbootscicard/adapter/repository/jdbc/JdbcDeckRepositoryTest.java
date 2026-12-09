package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JdbcDeckRepositoryTest extends JdbcRepositoryTestSupport {
    @Test void filtersDecksBySubjectAndTitle() {
        insertUser("user-1");
        var repository = new JdbcDeckRepository(jdbc);
        LocalDateTime now = LocalDateTime.now();
        repository.save(new Deck(UUID.randomUUID().toString(), "user-1", "Fisika Dasar",
                ScienceSubject.FISIKA, "", false, now, now));
        repository.save(new Deck(UUID.randomUUID().toString(), "user-1", "Kimia Dasar",
                ScienceSubject.KIMIA, "", false, now, now));
        assertEquals(1, repository.findByUserId("user-1", ScienceSubject.FISIKA, "fisika").size());
        assertEquals(2, repository.findByUserId("user-1", null, null).size());
        assertEquals(1, repository.findByUserId("user-1", ScienceSubject.FISIKA, "").size());
        Deck stored = repository.findByUserId("user-1", ScienceSubject.FISIKA, "fisika").get(0);
        assertEquals(stored, repository.findById(stored.id()).orElseThrow());
        assertTrue(repository.findById("missing").isEmpty());

        Deck updated = stored.withDetails("Fisika Lanjutan", ScienceSubject.FISIKA, "updated", true);
        assertEquals(updated, repository.save(updated));
        assertEquals(2, repository.countByUserId("user-1"));
        assertEquals(1, repository.findPublicDecks().size());
        assertEquals(repository.findPublicDecks(), repository.findAllPublicDecks());
        repository.deleteById(updated.id());
        repository.deleteById("missing");
        assertEquals(1, repository.countByUserId("user-1"));
    }
}
