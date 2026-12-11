package org.delcom.ifs25051springbootscicard.domain.entity;

import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record User(String id, String name, String email, String username, String password, Role role,
                   String photoPath, int streakDays, LocalDate lastStudyDate, LocalDateTime createdAt) {
    public User withProfile(String newName, String newPhotoPath) {
        return new User(id, newName, email, username, password, role, newPhotoPath, streakDays, lastStudyDate, createdAt);
    }

    public User withUsername(String newUsername) {
        return new User(id, name, email, newUsername, password, role, photoPath, streakDays, lastStudyDate, createdAt);
    }

    public User withPassword(String newPassword) {
        return new User(id, name, email, username, newPassword, role, photoPath, streakDays, lastStudyDate, createdAt);
    }
}
