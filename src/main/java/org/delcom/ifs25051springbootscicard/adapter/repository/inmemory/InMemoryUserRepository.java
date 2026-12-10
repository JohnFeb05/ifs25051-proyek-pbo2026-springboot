package org.delcom.ifs25051springbootscicard.adapter.repository.inmemory;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserRepository implements UserRepository {
    private final ConcurrentHashMap<String, User> data = new ConcurrentHashMap<>();
    public User save(User user) { data.put(user.id(), user); return user; }
    public Optional<User> findById(String id) { return Optional.ofNullable(data.get(id)); }
    public Optional<User> findByEmail(String email) { return data.values().stream().filter(u -> u.email() != null && u.email().equalsIgnoreCase(email)).findFirst(); }
    public Optional<User> findByUsername(String username) { return data.values().stream().filter(u -> u.username() != null && u.username().equalsIgnoreCase(username)).findFirst(); }
    public List<User> findAll() { return data.values().stream().sorted(Comparator.comparing(User::createdAt)).toList(); }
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
        User updated = new User(user.id(), user.name(), user.email(), user.username(), user.password(), user.role(),
                user.photoPath(), streak, today, user.createdAt());
        return save(updated);
    }
}
