package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JdbcUserRepositoryTest extends JdbcRepositoryTestSupport {
    @Test void savesAndFindsUserByEmail() {
        var repository = new JdbcUserRepository(jdbc);
        var user = new User(UUID.randomUUID().toString(), "Test", "test@example.test", null, "hash",
                Role.USER, null, 0, null, LocalDateTime.now());
        repository.save(user);
        assertEquals(user.id(), repository.findByEmail(user.email()).orElseThrow().id());
    }

    @Test void savesAndFindsAdminByUsernameWithoutEmail() {
        var repository = new JdbcUserRepository(jdbc);
        var user = new User(UUID.randomUUID().toString(), "Administrator", null, "admin", "hash",
                Role.ADMIN, null, 0, null, LocalDateTime.now());
        repository.save(user);

        var found = repository.findByUsername("ADMIN").orElseThrow();

        assertEquals(user.id(), found.id());
        assertNull(found.email());
    }

    @Test void insertsUserWithExistingStudyDate() {
        var repository = new JdbcUserRepository(jdbc);
        var user = new User(UUID.randomUUID().toString(), "Returning", "returning@example.test", "returning",
                "hash", Role.USER, null, 3, LocalDate.of(2026, 12, 8), LocalDateTime.now().withNano(0));

        repository.save(user);

        assertEquals(user, repository.findById(user.id()).orElseThrow());
    }

    @Test void updatesUsersRecordsStudyDaysAndReturnsAllRows() {
        var repository = new JdbcUserRepository(jdbc);
        LocalDateTime createdAt = LocalDateTime.now().withNano(0);
        var user = new User(UUID.randomUUID().toString(), "Test", "test@example.test", "tester", "hash",
                Role.USER, null, 0, null, createdAt);
        repository.save(user);
        assertEquals(user, repository.findById(user.id()).orElseThrow());
        assertTrue(repository.findById("missing").isEmpty());

        var updated = user.withProfile("Updated", "/uploads/photo.png");
        repository.save(updated);
        assertEquals(updated, repository.findByUsername("TESTER").orElseThrow());
        assertEquals(1, repository.findAll().size());

        LocalDate firstDay = LocalDate.of(2026, 12, 1);
        assertEquals(1, repository.recordStudyDay(user.id(), firstDay).streakDays());
        assertEquals(1, repository.recordStudyDay(user.id(), firstDay).streakDays());
        assertEquals(2, repository.recordStudyDay(user.id(), firstDay.plusDays(1)).streakDays());
        assertEquals(1, repository.recordStudyDay(user.id(), firstDay.plusDays(4)).streakDays());
        assertThrows(IllegalArgumentException.class, () -> repository.recordStudyDay("missing", firstDay));
        assertTrue(repository.findByEmail(null).isEmpty());
    }
}
