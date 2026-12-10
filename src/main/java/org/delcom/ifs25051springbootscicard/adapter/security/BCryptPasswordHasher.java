package org.delcom.ifs25051springbootscicard.adapter.security;

import org.delcom.ifs25051springbootscicard.domain.gateway.PasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.regex.Pattern;

public class BCryptPasswordHasher implements PasswordHasher {
    private static final Pattern BCRYPT_HASH = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Override
    public String hash(String rawPassword) {
        if (rawPassword == null) throw new IllegalArgumentException("Kata sandi wajib diisi.");
        return encoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) return false;
        return BCRYPT_HASH.matcher(hashedPassword).matches() && encoder.matches(rawPassword, hashedPassword);
    }
}
