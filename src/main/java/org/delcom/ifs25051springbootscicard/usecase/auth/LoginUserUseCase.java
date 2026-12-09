package org.delcom.ifs25051springbootscicard.usecase.auth;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.gateway.PasswordHasher;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import java.util.Locale;

public class LoginUserUseCase {
    private final UserRepository users;
    private final PasswordHasher passwords;

    public LoginUserUseCase(UserRepository users, PasswordHasher passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    public User execute(String username, String password) {
        String normalizedUsername = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        User user = users.findByUsername(normalizedUsername)
                .orElseThrow(() -> new IllegalArgumentException("Username atau kata sandi tidak valid."));
        if (!passwords.matches(password, user.password())) {
            throw new IllegalArgumentException("Username atau kata sandi tidak valid.");
        }
        if (passwords.needsRehash(user.password())) {
            user = users.save(user.withPassword(passwords.hash(password)));
        }
        return user;
    }
}
