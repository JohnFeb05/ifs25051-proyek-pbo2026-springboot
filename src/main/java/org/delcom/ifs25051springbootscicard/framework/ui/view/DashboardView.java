package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.usecase.deck.*;
import org.delcom.ifs25051springbootscicard.usecase.study.GetStudySummaryUseCase;
import java.util.List;

@Route(value = "dashboard", layout = org.delcom.ifs25051springbootscicard.framework.ui.MainLayout.class)
@PageTitle("Dashboard | SciCard")
public class DashboardView extends AuthenticatedView {
    private final GetDecksUseCase getDecks;
    private final CreateDeckUseCase createDeck;
    private final UpdateDeckUseCase updateDeck;
    private final DeleteDeckUseCase deleteDeck;
    private final GetStudySummaryUseCase summaryUseCase;
    private final VerticalLayout deckList = new VerticalLayout();
    private final ComboBox<ScienceSubject> subjectFilter = new ComboBox<>("Bidang sains");
    private final TextField search = new TextField("Cari judul deck");
    private final VerticalLayout summaryCards = new VerticalLayout();

    public DashboardView(GetDecksUseCase getDecks, CreateDeckUseCase createDeck, UpdateDeckUseCase updateDeck,
                        DeleteDeckUseCase deleteDeck, GetStudySummaryUseCase summaryUseCase) {
        this.getDecks = getDecks;
        this.createDeck = createDeck;
        this.updateDeck = updateDeck;
        this.deleteDeck = deleteDeck;
        this.summaryUseCase = summaryUseCase;
        addClassName("page-shell");
        setWidthFull();
        setPadding(true);
        subjectFilter.setItems(ScienceSubject.values());
        subjectFilter.setPlaceholder("Semua bidang");
        subjectFilter.setClearButtonVisible(true);
        search.setClearButtonVisible(true);
        subjectFilter.addValueChangeListener(event -> refreshDecks());
        search.addValueChangeListener(event -> refreshDecks());
        Button add = new Button("＋ Buat deck", event -> openDeckDialog(null));
        add.addClassName("primary-action");
        HorizontalLayout toolbar = new HorizontalLayout(search, subjectFilter, add);
        toolbar.addClassName("dashboard-toolbar");
        summaryCards.addClassName("summary-grid");
        deckList.setPadding(false);
        deckList.setWidthFull();
        deckList.addClassName("deck-list");
        add(welcomePanel(), summaryCards,
                toolbar, new H2("Koleksi deck"), deckList);
        refreshSummary();
        refreshDecks();
    }

    private Div welcomePanel() {
        String learnerName = user() == null ? "pelajar" : user().name();
        VerticalLayout copy = new VerticalLayout();
        copy.setPadding(false);
        copy.setSpacing(false);
        copy.addClassName("dashboard-hero-copy");
        copy.add(new Span("RUANG BELAJAR PRIBADI"),
                new H1("Siap belajar hari ini, " + learnerName + "?"),
                new Paragraph("Bangun kebiasaan belajar sains sedikit demi sedikit. Mulai dari satu kartu, lalu lanjutkan sesuai ritmemu."));
        copy.getChildren().findFirst().ifPresent(component -> component.addClassName("eyebrow"));
        Button explore = new Button("Temukan materi", event -> getUI().ifPresent(ui -> ui.navigate("explore")));
        explore.addClassName("primary-action");
        copy.add(explore);

        Div illustration = new Div(new Span("✦"));
        illustration.addClassName("dashboard-hero-art");
        Div hero = new Div(copy, illustration);
        hero.addClassName("dashboard-hero");
        return hero;
    }

    private void refreshSummary() {
        if (user() == null) return;
        var summary = summaryUseCase.execute(user().id());
        summaryCards.removeAll();
        summaryCards.add(summaryCard("Jatuh tempo hari ini", String.valueOf(summary.dueToday())),
                summaryCard("Kartu dikuasai", String.valueOf(summary.mastered())),
                summaryCard("Total deck", String.valueOf(summary.deckCount())),
                summaryCard("Study streak", user().streakDays() + " hari"));
    }

    private VerticalLayout summaryCard(String label, String value) {
        VerticalLayout card = new VerticalLayout(new Span(label), new Span(value));
        card.addClassName("summary-card");
        card.getChildren().skip(1).findFirst().ifPresent(component -> component.addClassName("summary-value"));
        return card;
    }

    private void refreshDecks() {
        if (user() == null) return;
        deckList.removeAll();
        List<Deck> decks = getDecks.byUser(user().id(), subjectFilter.getValue(), search.getValue());
        if (decks.isEmpty()) {
            Paragraph empty = new Paragraph("Belum ada deck yang cocok. Buat deck pertama Anda atau jelajahi materi publik.");
            empty.addClassName("empty-state");
            deckList.add(empty);
        }
        decks.forEach(deck -> {
            VerticalLayout card = new VerticalLayout();
            card.addClassName("deck-card");
            card.setWidthFull();
            card.add(new H3(deck.title()), new Span(deck.subject().name() + (deck.isPublic() ? " · Publik" : " · Privat")),
                    new Paragraph(deck.description() == null ? "" : deck.description()));
            Button open = new Button("Buka kartu", event -> getUI().ifPresent(ui -> ui.navigate("deck/" + deck.id())));
            Button edit = new Button("Edit", event -> openDeckDialog(deck));
            Button remove = new Button("Hapus", event -> {
                try {
                    deleteDeck.execute(user().id(), deck.id());
                    refreshSummary();
                    refreshDecks();
                } catch (RuntimeException exception) { Notification.show(exception.getMessage()); }
            });
            remove.addClassName("danger-button");
            card.add(new HorizontalLayout(open, edit, remove));
            deckList.add(card);
        });
    }

    private void openDeckDialog(Deck existing) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(existing == null ? "Buat deck" : "Edit deck");
        TextField title = new TextField("Judul");
        title.setWidthFull();
        title.setValue(existing == null ? "" : existing.title());
        ComboBox<ScienceSubject> subject = new ComboBox<>("Bidang sains");
        subject.setItems(ScienceSubject.values());
        subject.setValue(existing == null ? ScienceSubject.UMUM : existing.subject());
        subject.setWidthFull();
        TextArea description = new TextArea("Deskripsi");
        description.setWidthFull();
        description.setValue(existing == null || existing.description() == null ? "" : existing.description());
        Checkbox isPublic = new Checkbox("Jadikan publik");
        isPublic.setValue(existing != null && existing.isPublic());
        Button save = new Button("Simpan", event -> {
            try {
                if (existing == null) createDeck.execute(user().id(), title.getValue(), subject.getValue(), description.getValue(), isPublic.getValue());
                else updateDeck.execute(user().id(), existing.id(), title.getValue(), subject.getValue(), description.getValue(), isPublic.getValue());
                dialog.close();
                refreshSummary();
                refreshDecks();
            } catch (RuntimeException exception) { Notification.show(exception.getMessage()); }
        });
        Button cancel = new Button("Batal", event -> dialog.close());
        dialog.add(title, subject, description, isPublic);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }
}
