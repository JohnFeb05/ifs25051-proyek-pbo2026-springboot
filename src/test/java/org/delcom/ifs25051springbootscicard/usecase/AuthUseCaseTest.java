package org.delcom.ifs25051springbootscicard.usecase;

import org.delcom.ifs25051springbootscicard.adapter.repository.inmemory.InMemoryUserRepository;
import org.delcom.ifs25051springbootscicard.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.usecase.auth.LoginUserUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.RegisterUserUseCase;
import org.delcom.ifs25051springbootscicard.usecase.auth.SeedAdminUseCase;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthUseCaseTest {
    @Test void passwordHasherValidatesInputsAndRejectsNonBcryptHashes() {
        var hasher = new BCryptPasswordHasher();
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(null));
        String bcryptHash = hasher.hash("strong-pass");
        assertTrue(hasher.matches("strong-pass", bcryptHash));
        assertFalse(hasher.matches("another-pass", bcryptHash));
        assertFalse(hasher.matches(null, bcryptHash));
        assertFalse(hasher.matches("strong-pass", null));
        assertFalse(hasher.matches("strong-pass", "not-a-hash"));
        assertFalse(hasher.matches("another-pass", "0".repeat(64)));
    }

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

    @Test void seededAdminPasswordStaysSynchronizedWithConfiguration() {
        var users = new InMemoryUserRepository();
        var hasher = new BCryptPasswordHasher();
        var seed = new SeedAdminUseCase(users, hasher);
        seed.execute("Administrator", "admin", "strong-pass");

        var loggedIn = new LoginUserUseCase(users, hasher).execute("ADMIN", "strong-pass");

        assertEquals(Role.ADMIN, loggedIn.role());
        assertEquals("admin", loggedIn.username());
        assertNull(loggedIn.email());

        String originalHash = loggedIn.password();
        seed.execute("Administrator", "admin", "strong-pass");
        assertEquals(originalHash, users.findByUsername("admin").orElseThrow().password());

        seed.execute("Administrator", "admin", "updated-pass");
        assertThrows(IllegalArgumentException.class,
                () -> new LoginUserUseCase(users, hasher).execute("admin", "strong-pass"));
        assertEquals(loggedIn.id(),
                new LoginUserUseCase(users, hasher).execute("admin", "updated-pass").id());
    }
}
