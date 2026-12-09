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
    }
}
