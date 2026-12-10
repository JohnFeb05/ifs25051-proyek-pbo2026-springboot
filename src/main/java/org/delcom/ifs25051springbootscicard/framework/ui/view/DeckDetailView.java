package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.gateway.FileStorage;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.framework.ui.MainLayout;
import org.delcom.ifs25051springbootscicard.framework.ui.component.*;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.*;
import java.util.List;

@Route(value = "deck/:deckId", layout = MainLayout.class)
@PageTitle("Detail deck | SciCard")
public class DeckDetailView extends AuthenticatedView {
    private final DeckRepository decks;
    private final GetFlashcardsUseCase getCards;
    private final CreateFlashcardUseCase createCard;
    private final UpdateFlashcardUseCase updateCard;
    private final DeleteFlashcardUseCase deleteCard;
    private final GenerateAiFlashcardsUseCase generateAi;
    private final FileStorage storage;
    private final VerticalLayout content = new VerticalLayout();
    private String deckId;
    private Deck deck;

    public DeckDetailView(DeckRepository decks, GetFlashcardsUseCase getCards, CreateFlashcardUseCase createCard,
                          UpdateFlashcardUseCase updateCard, DeleteFlashcardUseCase deleteCard,
                          GenerateAiFlashcardsUseCase generateAi, FileStorage storage) {
        this.decks = decks;
        this.getCards = getCards;
        this.createCard = createCard;
        this.updateCard = updateCard;
        this.deleteCard = deleteCard;
        this.generateAi = generateAi;
        this.storage = storage;
        addClassName("page-shell");
        setWidthFull();
        content.setPadding(false);
        add(content);
    }

    @Override public void beforeEnter(BeforeEnterEvent event) {
        super.beforeEnter(event);
        if (user() == null) return;
        deckId = event.getRouteParameters().get("deckId").orElse("");
        try {
            deck = decks.findById(deckId).orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
            load();
        } catch (RuntimeException exception) {
            content.removeAll();
            content.add(new Paragraph(exception.getMessage()));
        }
    }

    private void load() {
        content.removeAll();
        content.add(new H2(deck.title()), new Paragraph(deck.description() == null ? "" : deck.description()),
                new Span(deck.subject().name() + (deck.isPublic() ? " · Publik" : " · Privat")));
        content.add(createActions());
        List<Flashcard> cards = getCards.execute(user().id(), deckId);
        if (cards.isEmpty()) {
            content.add(new Paragraph("Deck ini belum memiliki kartu."));
        } else {
            cards.forEach(this::addFlashcard);
        }
    }

    private HorizontalLayout createActions() {
        Button add = new Button("Tambah flashcard", event -> openEditor(null));
        Button ai = new Button("Buat dengan AI", event -> openAi());
        Button study = new Button("Mulai belajar", event -> getUI().ifPresent(ui -> ui.navigate("study/" + deckId)));
        Button quiz = new Button("Kuis", event -> getUI().ifPresent(ui -> ui.navigate("quiz/" + deckId)));
        boolean owner = deck.userId().equals(user().id());
        HorizontalLayout actions = new HorizontalLayout(study, quiz);
        actions.addClassName("deck-actions");
        if (owner) actions.add(add, ai);
        return actions;
    }

    private void addFlashcard(Flashcard card) {
        VerticalLayout cardPanel = new VerticalLayout();
        cardPanel.addClassNames("surface", "deck-flashcard");
        cardPanel.setWidthFull();
        cardPanel.add(new H2("Pertanyaan"), new ScienceFormulaRenderer(card.frontText()),
                new H2("Jawaban"), new ScienceFormulaRenderer(card.backText()),
                new Span("Kesulitan: " + card.difficultyLevel().name()));
        addHint(cardPanel, card);
        addImage(cardPanel, card);
        if (deck.userId().equals(user().id())) addCardActions(cardPanel, card);
        content.add(cardPanel);
    }

    private void addHint(VerticalLayout cardPanel, Flashcard card) {
        if (card.hint() != null && !card.hint().isBlank()) {
            cardPanel.add(new Paragraph("Petunjuk: " + card.hint()));
        }
    }

    private void addImage(VerticalLayout cardPanel, Flashcard card) {
        if (card.imagePath() == null || card.imagePath().isBlank()) return;
        Image image = new Image(card.imagePath(), "Diagram flashcard");
        image.setMaxWidth("240px");
        image.getStyle().set("cursor", "zoom-in");
        image.addClickListener(event -> new ImageZoomModal(card.imagePath()).open());
        cardPanel.add(image);
    }

    private void addCardActions(VerticalLayout cardPanel, Flashcard card) {
        Button edit = new Button("Edit", event -> openEditor(card));
        Button remove = new Button("Hapus", event -> {
            try {
                deleteCard.execute(user().id(), card.id());
                load();
            } catch (RuntimeException exception) {
                Notification.show(exception.getMessage());
            }
        });
        cardPanel.add(new HorizontalLayout(edit, remove));
    }

    private void openEditor(Flashcard card) {
        new FlashcardDialog(card, data -> {
            try {
                String image = data.image() == null ? data.existingImagePath()
                        : storage.store(data.image(), data.imageFilename());
                if (card == null) createCard.execute(user().id(), deckId, data.front(), data.back(),
                        data.hint(), image, data.difficulty());
                else updateCard.execute(user().id(), card.id(), data.front(), data.back(),
                        data.hint(), image, data.difficulty());
                load();
            } catch (RuntimeException exception) { Notification.show(exception.getMessage(), 5000, Notification.Position.MIDDLE); }
        }).open();
    }

    private void openAi() {
        new AiGenerateDialog(generateAi, generated -> {
            try {
                generateAi.save(user().id(), deckId, generated);
                Notification.show("Flashcard berhasil disimpan.");
                load();
            } catch (RuntimeException exception) { Notification.show(exception.getMessage(), 5000, Notification.Position.MIDDLE); }
        }).open();
    }
}
