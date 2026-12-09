package org.delcom.ifs25051springbootscicard.usecase.auth;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.domain.gateway.PasswordHasher;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

public class RegisterUserUseCase {
    private final UserRepository users;
    private final PasswordHasher passwords;

    public RegisterUserUseCase(UserRepository users, PasswordHasher passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    public User execute(String username, String password) {
        String normalizedUsername = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (!normalizedUsername.matches("^[a-z0-9][a-z0-9._-]{2,29}$")
                || password == null || password.length() < 8) {
            throw new IllegalArgumentException("Username (3-30 karakter) dan kata sandi minimal 8 karakter wajib diisi.");
        }
        if (users.findByUsername(normalizedUsername).isPresent()) {
            throw new IllegalArgumentException("Username sudah digunakan.");
        }
        return users.save(new User(UUID.randomUUID().toString(), normalizedUsername, null, normalizedUsername,
                passwords.hash(password), Role.USER, null, 0, null, LocalDateTime.now()));
    }
}
