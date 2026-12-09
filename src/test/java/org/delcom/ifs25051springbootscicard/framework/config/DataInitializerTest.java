package org.delcom.ifs25051springbootscicard.framework.config;

import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryUserRepository;
import org.delcom.ifs25051springbootscicard.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.usecase.auth.SeedAdminUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataInitializerTest {
    @Test
    void backfillsValidUniqueUsernamesFromVariousEmailForms() {
        var users = new InMemoryUserRepository();
        LocalDateTime created = LocalDateTime.of(2026, 12, 1, 0, 0);
        users.save(user("existing", "name@example.test", "existing", created));
        users.save(user("no-email", null, null, created.plusSeconds(1)));
        users.save(user("blank-local", "@example.test", "", created.plusSeconds(2)));
        users.save(user("short", "ab@example.test", null, created.plusSeconds(3)));
        users.save(user("invalid-start", "!foo@example.test", null, created.plusSeconds(4)));
        users.save(user("no-at", "NoAt", null, created.plusSeconds(5)));
        users.save(user("long", "abcdefghijklmnopqrstuvwxyz0123456789@example.test", null,
                created.plusSeconds(6)));

        var initializer = new DataInitializer(
                new SeedAdminUseCase(users, new BCryptPasswordHasher()), users);
        initializer.run(new DefaultApplicationArguments());

        assertEquals("existing", users.findById("existing").orElseThrow().username());
        assertEquals("user", users.findById("no-email").orElseThrow().username());
        assertEquals("user2", users.findById("blank-local").orElseThrow().username());
        assertEquals("userab", users.findById("short").orElseThrow().username());
        assertEquals("user_foo", users.findById("invalid-start").orElseThrow().username());
        assertEquals("noat", users.findById("no-at").orElseThrow().username());
        assertEquals(30, users.findById("long").orElseThrow().username().length());
    }

    private static User user(String id, String email, String username, LocalDateTime createdAt) {
        return new User(id, id, email, username, "hash", Role.USER, null, 0, null, createdAt);
    }
}
