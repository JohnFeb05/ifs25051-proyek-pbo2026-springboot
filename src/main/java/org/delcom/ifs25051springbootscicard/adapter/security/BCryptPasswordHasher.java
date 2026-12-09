package org.delcom.ifs25051springbootscicard.adapter.security;

import org.delcom.ifs25051springbootscicard.domain.gateway.PasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;

public class BCryptPasswordHasher implements PasswordHasher {
    private static final Pattern BCRYPT_HASH = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    private static final Pattern LEGACY_SHA256_HASH = Pattern.compile("^[0-9a-f]{64}$");
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Override
    public String hash(String rawPassword) {
        if (rawPassword == null) throw new IllegalArgumentException("Kata sandi wajib diisi.");
        return encoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) return false;
        if (BCRYPT_HASH.matcher(hashedPassword).matches()) {
            return encoder.matches(rawPassword, hashedPassword);
        }
        if (!LEGACY_SHA256_HASH.matcher(hashedPassword).matches()) return false;
        return MessageDigest.isEqual(legacyHash(rawPassword).getBytes(StandardCharsets.US_ASCII),
                hashedPassword.getBytes(StandardCharsets.US_ASCII));
    }

    @Override
    public boolean needsRehash(String hashedPassword) {
        return hashedPassword == null || !BCRYPT_HASH.matcher(hashedPassword).matches();
    }

    private static String legacyHash(String rawPassword) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(rawPassword.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 tidak tersedia.", exception);
        }
    }
}
