package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JdbcUserRepositoryTest extends JdbcRepositoryTestSupport {
    @Test void savesAndFindsUserByEmail() {
        var repository = new JdbcUserRepository(jdbc);
        var user = new User(UUID.randomUUID().toString(), "Test", "test@example.test", null, "hash",
                Role.USER, null, 0, null, LocalDateTime.now());
        repository.save(user);
        assertEquals(user.id(), repository.findByEmail(user.email()).orElseThrow().id());
    }

    @Test void savesAndFindsAdminByUsernameWithoutEmail() {
        var repository = new JdbcUserRepository(jdbc);
        var user = new User(UUID.randomUUID().toString(), "Administrator", null, "admin", "hash",
                Role.ADMIN, null, 0, null, LocalDateTime.now());
        repository.save(user);

        var found = repository.findByUsername("ADMIN").orElseThrow();

        assertEquals(user.id(), found.id());
        assertNull(found.email());
    }
}
