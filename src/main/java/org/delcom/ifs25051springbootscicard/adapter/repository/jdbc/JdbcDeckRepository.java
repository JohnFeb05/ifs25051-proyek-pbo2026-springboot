package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class JdbcDeckRepository implements DeckRepository {
    private static final RowMapper<Deck> MAPPER = (rs, row) -> new Deck(
            rs.getString("id"), rs.getString("user_id"), rs.getString("title"),
            ScienceSubject.valueOf(rs.getString("subject")), rs.getString("description"), rs.getBoolean("is_public"),
            rs.getTimestamp("created_at").toLocalDateTime(), rs.getTimestamp("updated_at").toLocalDateTime());
    private final JdbcTemplate jdbc;
    public JdbcDeckRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Deck save(Deck deck) {
        int updated = jdbc.update("UPDATE decks SET user_id=?,title=?,subject=?,description=?,is_public=?,created_at=?,updated_at=? WHERE id=?",
                deck.userId(), deck.title(), deck.subject().name(), deck.description(), deck.isPublic(),
                Timestamp.valueOf(deck.createdAt()), Timestamp.valueOf(deck.updatedAt()), deck.id());
        if (updated == 0) jdbc.update("INSERT INTO decks (id,user_id,title,subject,description,is_public,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?)",
                deck.id(), deck.userId(), deck.title(), deck.subject().name(), deck.description(), deck.isPublic(),
                Timestamp.valueOf(deck.createdAt()), Timestamp.valueOf(deck.updatedAt()));
        return deck;
    }

    public Optional<Deck> findById(String id) { return jdbc.query("SELECT * FROM decks WHERE id=?", MAPPER, id).stream().findFirst(); }
    public List<Deck> findByUserId(String userId, ScienceSubject subject, String query) {
        StringBuilder sql = new StringBuilder("SELECT * FROM decks WHERE user_id=?");
        java.util.List<Object> args = new java.util.ArrayList<>();
        args.add(userId);
        if (subject != null) {
            sql.append(" AND subject=?");
            args.add(subject.name());
        }
        if (query != null && !query.isBlank()) {
            sql.append(" AND LOWER(title) LIKE ?");
            args.add("%" + query.toLowerCase(java.util.Locale.ROOT) + "%");
        }
        sql.append(" ORDER BY updated_at DESC");
        return jdbc.query(sql.toString(), MAPPER, args.toArray());
    }
    public List<Deck> findPublicDecks() { return findAllPublicDecks(); }
    public List<Deck> findAllPublicDecks() { return jdbc.query("SELECT * FROM decks WHERE is_public=TRUE ORDER BY updated_at DESC", MAPPER); }
    public void deleteById(String id) { jdbc.update("DELETE FROM decks WHERE id=?", id); }
    public int countByUserId(String userId) { return jdbc.queryForObject("SELECT COUNT(*) FROM decks WHERE user_id=?", Integer.class, userId); }
}
