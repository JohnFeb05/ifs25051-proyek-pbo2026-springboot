package org.delcom.ifs25051springbootscicard.domain.gateway;

public interface PasswordHasher {
    String hash(String rawPassword);
    boolean matches(String rawPassword, String hashedPassword);
}
