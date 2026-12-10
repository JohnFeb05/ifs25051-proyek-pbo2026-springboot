package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {
    private static final RowMapper<User> MAPPER = (rs, row) -> new User(
            rs.getString("id"), rs.getString("name"), rs.getString("email"), rs.getString("username"), rs.getString("password"),
            Role.valueOf(rs.getString("role")), rs.getString("photo_path"), rs.getInt("streak_days"),
            rs.getDate("last_study_date") == null ? null : rs.getDate("last_study_date").toLocalDate(),
            rs.getTimestamp("created_at").toLocalDateTime());
    private final JdbcTemplate jdbc;
    public JdbcUserRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public User save(User user) {
        int updated = jdbc.update("UPDATE users SET name=?, email=?, username=?, password=?, role=?, photo_path=?, streak_days=?, last_study_date=?, created_at=? WHERE id=?",
                user.name(), user.email(), user.username(), user.password(), user.role().name(), user.photoPath(), user.streakDays(),
                user.lastStudyDate() == null ? null : Date.valueOf(user.lastStudyDate()),
                Timestamp.valueOf(user.createdAt()), user.id());
        if (updated == 0) jdbc.update("INSERT INTO users (id,name,email,username,password,role,photo_path,streak_days,last_study_date,created_at) VALUES (?,?,?,?,?,?,?,?,?,?)",
                user.id(), user.name(), user.email(), user.username(), user.password(), user.role().name(), user.photoPath(),
                user.streakDays(), user.lastStudyDate() == null ? null : Date.valueOf(user.lastStudyDate()),
                Timestamp.valueOf(user.createdAt()));
        return user;
    }

    public Optional<User> findById(String id) { return jdbc.query("SELECT * FROM users WHERE id=?", MAPPER, id).stream().findFirst(); }
    public Optional<User> findByEmail(String email) { return jdbc.query("SELECT * FROM users WHERE LOWER(email)=LOWER(?)", MAPPER, email).stream().findFirst(); }
    public Optional<User> findByUsername(String username) { return jdbc.query("SELECT * FROM users WHERE LOWER(username)=LOWER(?)", MAPPER, username).stream().findFirst(); }
    public List<User> findAll() { return jdbc.query("SELECT * FROM users ORDER BY created_at", MAPPER); }
    public User recordStudyDay(String userId, LocalDate today) {
        User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("Pengguna tidak ditemukan."));
        int streak;
        if (today.equals(user.lastStudyDate())) {
            streak = user.streakDays();
        } else if (today.minusDays(1).equals(user.lastStudyDate())) {
            streak = user.streakDays() + 1;
        } else {
            streak = 1;
        }
        return save(new User(user.id(), user.name(), user.email(), user.username(), user.password(), user.role(),
                user.photoPath(), streak, today, user.createdAt()));
    }
}
