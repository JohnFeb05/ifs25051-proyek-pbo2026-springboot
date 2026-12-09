package org.delcom.ifs25051springbootscicard.usecase.auth;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.gateway.FileStorage;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import java.io.InputStream;

public class UpdateProfileUseCase {
    private final UserRepository users;
    private final FileStorage storage;

    public UpdateProfileUseCase(UserRepository users, FileStorage storage) {
        this.users = users;
        this.storage = storage;
    }

    public User execute(String userId, String name, InputStream photo, String filename) {
        User current = users.findById(userId).orElseThrow(() -> new IllegalArgumentException("Pengguna tidak ditemukan."));
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong.");
        String photoPath = photo == null ? current.photoPath() : storage.store(photo, filename);
        return users.save(current.withProfile(name.trim(), photoPath));
    }
}
