package org.delcom.ifs25051springbootscicard.framework.security;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AuthSessionTest {
    @Test
    void sessionStoresUserRoleAndClearsUserOnSignOut() {
        MockVaadin.setup();
        try {
            User regularUser = user(Role.USER);
            AuthSession.signIn(regularUser);

            assertSame(regularUser, AuthSession.currentUser());
            assertFalse(AuthSession.isAdmin());

            User administrator = user(Role.ADMIN);
            AuthSession.signIn(administrator);

            assertSame(administrator, AuthSession.currentUser());
            assertTrue(AuthSession.isAdmin());

            AuthSession.signOut();
            assertNull(AuthSession.currentUser());
            assertFalse(AuthSession.isAdmin());
        } finally {
            MockVaadin.tearDown();
        }
    }

    @Test
    void signInRequiresAnActiveVaadinSession() {
        assertNull(AuthSession.currentUser());
        assertFalse(AuthSession.isAdmin());
        assertDoesNotThrow(AuthSession::signOut);
        assertThrows(IllegalStateException.class, () -> AuthSession.signIn(user(Role.USER)));
    }

    private static User user(Role role) {
        return new User("user-1", "Test User", "test@example.com", "test", "hash", role,
                null, 0, LocalDate.now(), LocalDateTime.now());
    }
}
