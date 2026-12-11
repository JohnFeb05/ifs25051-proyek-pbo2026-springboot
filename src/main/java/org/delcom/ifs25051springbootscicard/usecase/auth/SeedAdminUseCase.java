package org.delcom.ifs25051springbootscicard.usecase.auth;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.domain.gateway.PasswordHasher;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

public class SeedAdminUseCase {
    private final UserRepository users;
    private final PasswordHasher passwords;

    public SeedAdminUseCase(UserRepository users, PasswordHasher passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    public void execute(String name, String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) return;
        String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
        var existing = users.findByUsername(normalizedUsername);
        if (existing.isEmpty()) {
            users.save(new User(UUID.randomUUID().toString(), name == null || name.isBlank() ? "Administrator" : name,
                    null, normalizedUsername, passwords.hash(password), Role.ADMIN, null, 0, null, LocalDateTime.now()));
        } else if (!passwords.matches(password, existing.get().password())) {
            users.save(existing.get().withPassword(passwords.hash(password)));
        }
    }
}
