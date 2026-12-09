package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.repository.FlashcardRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class JdbcFlashcardRepository implements FlashcardRepository {
    private static final RowMapper<Flashcard> MAPPER = (rs, row) -> new Flashcard(
            rs.getString("id"), rs.getString("deck_id"), rs.getString("front_text"), rs.getString("back_text"),
            rs.getString("hint"), rs.getString("image_path"), DifficultyLevel.valueOf(rs.getString("difficulty_level")),
            rs.getTimestamp("created_at").toLocalDateTime(), rs.getTimestamp("updated_at").toLocalDateTime());
    private final JdbcTemplate jdbc;
    public JdbcFlashcardRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Flashcard save(Flashcard card) {
        int updated = jdbc.update("UPDATE flashcards SET deck_id=?,front_text=?,back_text=?,hint=?,image_path=?,difficulty_level=?,created_at=?,updated_at=? WHERE id=?",
                card.deckId(), card.frontText(), card.backText(), card.hint(), card.imagePath(), card.difficultyLevel().name(),
                Timestamp.valueOf(card.createdAt()), Timestamp.valueOf(card.updatedAt()), card.id());
        if (updated == 0) jdbc.update("INSERT INTO flashcards (id,deck_id,front_text,back_text,hint,image_path,difficulty_level,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?)",
                card.id(), card.deckId(), card.frontText(), card.backText(), card.hint(), card.imagePath(),
                card.difficultyLevel().name(), Timestamp.valueOf(card.createdAt()), Timestamp.valueOf(card.updatedAt()));
        return card;
    }

    public Optional<Flashcard> findById(String id) { return jdbc.query("SELECT * FROM flashcards WHERE id=?", MAPPER, id).stream().findFirst(); }
    public List<Flashcard> findByDeckId(String deckId) { return jdbc.query("SELECT * FROM flashcards WHERE deck_id=? ORDER BY created_at", MAPPER, deckId); }
    public void deleteById(String id) { jdbc.update("DELETE FROM flashcards WHERE id=?", id); }
    public void deleteByDeckId(String deckId) { jdbc.update("DELETE FROM flashcards WHERE deck_id=?", deckId); }
    public int countByDeckId(String deckId) { return jdbc.queryForObject("SELECT COUNT(*) FROM flashcards WHERE deck_id=?", Integer.class, deckId); }
}
