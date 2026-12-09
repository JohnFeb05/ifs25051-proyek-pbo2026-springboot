package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.framework.ui.MainLayout;
import org.delcom.ifs25051springbootscicard.usecase.admin.GetAllUsersUseCase;
import org.delcom.ifs25051springbootscicard.usecase.deck.GetDecksUseCase;
import java.util.List;

@Route(value = "admin", layout = MainLayout.class)
@PageTitle("Admin | SciCard")
public class AdminUsersView extends AuthenticatedView {
    private final GetAllUsersUseCase users;
    private final GetDecksUseCase decks;
    public AdminUsersView(GetAllUsersUseCase users, GetDecksUseCase decks) {
        this.users = users;
        this.decks = decks;
        addClassName("page-shell");
        setWidthFull();
    }

    @Override public void beforeEnter(BeforeEnterEvent event) {
        super.beforeEnter(event);
        if (user() == null || !requireAdmin()) return;
        removeAll();
        add(new H2("Panel admin · Pengguna"));
        Grid<GetAllUsersUseCase.UserSummary> grid = new Grid<>();
        grid.addColumn(row -> row.user().name()).setHeader("Nama");
        grid.addColumn(row -> row.user().username() == null ? row.user().email() : row.user().username()).setHeader("Login");
        grid.addColumn(row -> row.user().role().name()).setHeader("Role");
        grid.addColumn(GetAllUsersUseCase.UserSummary::deckCount).setHeader("Jumlah deck");
        grid.setItems(users.execute());
        add(grid, new H3("Inspeksi deck publik"));
        List<Deck> publicDecks = decks.allPublicDecks();
        if (publicDecks.isEmpty()) add(new Paragraph("Belum ada deck publik."));
        publicDecks.forEach(deck -> add(new Paragraph(deck.title() + " · " + deck.subject() + " · pemilik " + deck.userId())));
    }
}
