package org.delcom.ifs25051springbootscicard.domain.repository;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(String id);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    User recordStudyDay(String userId, LocalDate today);
}
