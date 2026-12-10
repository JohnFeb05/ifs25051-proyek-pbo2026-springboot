package org.delcom.ifs25051springbootscicard.usecase.admin;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import java.util.List;

public class GetAllUsersUseCase {
    private final UserRepository users;
    private final DeckRepository decks;
    public GetAllUsersUseCase(UserRepository users, DeckRepository decks) { this.users = users; this.decks = decks; }
    public List<UserSummary> execute() {
        return users.findAll().stream().map(user -> new UserSummary(user, decks.countByUserId(user.id()))).toList();
    }
    public record UserSummary(User user, int deckCount) {}
}
