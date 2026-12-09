package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25051springbootscicard.framework.ui.MainLayout;
import org.delcom.ifs25051springbootscicard.usecase.deck.ClonePublicDeckUseCase;
import org.delcom.ifs25051springbootscicard.usecase.deck.GetDecksUseCase;

@Route(value = "explore", layout = MainLayout.class)
@PageTitle("Jelajahi | SciCard")
public class ExploreView extends AuthenticatedView {
    public ExploreView(GetDecksUseCase decks, ClonePublicDeckUseCase cloneDeck) {
        addClassName("page-shell");
        setWidthFull();
        add(new H2("Jelajahi deck publik"));
        if (user() != null) {
            decks.publicDecks().stream().filter(deck -> !deck.userId().equals(user().id())).forEach(deck -> {
                VerticalLayout item = new VerticalLayout();
                item.addClassName("deck-card");
                item.add(new H3(deck.title()), new Paragraph(deck.subject().name()),
                        new Paragraph(deck.description() == null ? "" : deck.description()));
                item.add(new Button("Salin ke koleksiku", event -> {
                    try {
                        var copied = cloneDeck.execute(user().id(), deck.id());
                        Notification.show("Deck berhasil disalin.");
                        getUI().ifPresent(ui -> ui.navigate("deck/" + copied.id()));
                    } catch (RuntimeException exception) { Notification.show(exception.getMessage()); }
                }));
                add(item);
            });
        }
    }
}
