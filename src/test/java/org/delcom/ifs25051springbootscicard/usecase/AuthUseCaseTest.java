package org.delcom.ifs25051springbootscicard.usecase;

import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryUserRepository;
import org.delcom.ifs25051springbootscicard.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.framework.config.DataInitializer;
import org.delcom.ifs25051springbootscicard.usecase.auth.LoginUserUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.RegisterUserUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.SeedAdminUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.*;

class AuthUseCaseTest {
    @Test void registrationRequiresUniqueUsernameAndHashesPassword() {
        var users = new InMemoryUserRepository();
        var hasher = new BCryptPasswordHasher();
        var register = new RegisterUserUseCase(users, hasher);
        var registered = register.execute("ada", "strong-pass");
        assertEquals("ada", registered.name());
        assertEquals("ada", registered.username());
        assertNull(registered.email());
        assertNotEquals("strong-pass", registered.password());
        assertTrue(registered.password().startsWith("$2"));
        assertNotEquals(registered.password(), hasher.hash("strong-pass"));
        assertTrue(hasher.matches("strong-pass", registered.password()));
        assertThrows(IllegalArgumentException.class,
                () -> register.execute("ADA", "strong-pass"));
        assertEquals(registered.id(), new LoginUserUseCase(users, hasher)
                .execute("ADA", "strong-pass").id());
        assertThrows(IllegalArgumentException.class,
                () -> new LoginUserUseCase(users, hasher).execute("ada@example.com", "strong-pass"));
    }

    @Test void seededAdminCanLogInWithUsername() {
        var users = new InMemoryUserRepository();
        var hasher = new BCryptPasswordHasher();
        new SeedAdminUseCase(users, hasher).execute("Administrator", "admin", "strong-pass");

        var loggedIn = new LoginUserUseCase(users, hasher).execute("ADMIN", "strong-pass");

        assertEquals(Role.ADMIN, loggedIn.role());
        assertEquals("admin", loggedIn.username());
        assertNull(loggedIn.email());
    }

    @Test void upgradesLegacySha256HashAfterSuccessfulLogin() throws Exception {
        var users = new InMemoryUserRepository();
        var hasher = new BCryptPasswordHasher();
        String oldHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest("legacy-pass".getBytes(StandardCharsets.UTF_8)));
        LocalDateTime created = LocalDateTime.now();
        var legacyUser = users.save(new User("legacy", "Legacy", "legacy@example.com", null,
                oldHash, Role.USER, null, 0, null, created));
        users.save(new User("legacy2", "Legacy Two", "legacy@another.example", null,
                oldHash, Role.USER, null, 0, null, created.plusSeconds(1)));
        new DataInitializer(new SeedAdminUseCase(users, hasher), users).run(new DefaultApplicationArguments());

        var loggedIn = new LoginUserUseCase(users, hasher).execute("legacy", "legacy-pass");

        assertEquals(legacyUser.id(), loggedIn.id());
        assertEquals("legacy2", users.findById("legacy2").orElseThrow().username());
        assertTrue(loggedIn.password().startsWith("$2"));
        assertTrue(hasher.matches("legacy-pass", loggedIn.password()));
        assertThrows(IllegalArgumentException.class,
                () -> new LoginUserUseCase(users, hasher).execute("legacy@example.com", "legacy-pass"));
    }
}
