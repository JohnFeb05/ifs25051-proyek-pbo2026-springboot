package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.github.mvysny.kaributesting.v10.ButtonKt;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.gateway.FileStorage;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.CreateFlashcardUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.DeleteFlashcardUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.GenerateAiFlashcardsUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.GetFlashcardsUseCase;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.UpdateFlashcardUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeckDetailViewTest {
    private static final String DECK_ID = "deck-1";
    private static final User USER = new User(
            "user-1", "Test User", "test@example.com", "test", "hash", Role.USER,
            null, 0, LocalDate.now(), LocalDateTime.now());

    private DeckRepository decks;
    private GetFlashcardsUseCase getCards;
    private CreateFlashcardUseCase createCard;
    private UpdateFlashcardUseCase updateCard;
    private DeleteFlashcardUseCase deleteCard;
    private GenerateAiFlashcardsUseCase generateAi;
    private FileStorage storage;

    @BeforeEach
    void setUp() {
        MockVaadin.setup();
        AuthSession.signIn(USER);
        decks = mock(DeckRepository.class);
        getCards = mock(GetFlashcardsUseCase.class);
        createCard = mock(CreateFlashcardUseCase.class);
        updateCard = mock(UpdateFlashcardUseCase.class);
        deleteCard = mock(DeleteFlashcardUseCase.class);
        generateAi = mock(GenerateAiFlashcardsUseCase.class);
        storage = mock(FileStorage.class);
    }

    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    void rendersOwnedDeckAndCardActions() {
        Deck deck = deck(USER.id(), false);
        Flashcard card = Flashcard.create(
                DECK_ID, "Question", "Answer", "Hint text", "/diagram.png", DifficultyLevel.EASY);
        when(decks.findById(DECK_ID)).thenReturn(Optional.of(deck));
        when(getCards.execute(USER.id(), DECK_ID)).thenReturn(List.of(card));

        DeckDetailView view = createView();
        enter(view);

        assertEquals(deck.title(), find(view, H2.class,
                heading -> deck.title().equals(heading.getText())).getText());
        assertNotNull(find(view, Paragraph.class,
                paragraph -> "Petunjuk: Hint text".equals(paragraph.getText())));
        assertEquals("/diagram.png", find(view, Image.class,
                image -> "/diagram.png".equals(image.getSrc())).getSrc());
        assertNotNull(find(view, Button.class, button -> "Tambah flashcard".equals(button.getText())));
        assertNotNull(find(view, Button.class, button -> "Buat dengan AI".equals(button.getText())));

        Button remove = find(view, Button.class, button -> "Hapus".equals(button.getText()));
        ButtonKt._click(remove);
        verify(deleteCard).execute(USER.id(), card.id());
        verify(getCards, times(2)).execute(USER.id(), DECK_ID);
    }

    @Test
    void hidesOwnerActionsForAnotherUsersPublicDeckAndShowsEmptyState() {
        Deck publicDeck = deck("another-user", true);
        when(decks.findById(DECK_ID)).thenReturn(Optional.of(publicDeck));
        when(getCards.execute(USER.id(), DECK_ID)).thenReturn(List.of());

        DeckDetailView view = createView();
        enter(view);

        assertNotNull(find(view, Paragraph.class,
                paragraph -> "Deck ini belum memiliki kartu.".equals(paragraph.getText())));
        assertNull(findOrNull(view, Button.class,
                button -> "Tambah flashcard".equals(button.getText())));
        assertNull(findOrNull(view, Button.class,
                button -> "Edit".equals(button.getText())));

        Flashcard publicCard = Flashcard.create(
                DECK_ID, "Question", "Answer", null, null, DifficultyLevel.EASY);
        when(getCards.execute(USER.id(), DECK_ID)).thenReturn(List.of(publicCard));
        DeckDetailView publicView = createView();
        enter(publicView);

        assertNull(findOrNull(publicView, Paragraph.class,
                paragraph -> paragraph.getText().startsWith("Petunjuk:")));
        assertNull(findOrNull(publicView, Image.class, image -> true));
        assertNull(findOrNull(publicView, Button.class,
                button -> "Hapus".equals(button.getText())));
    }

    @Test
    void displaysRepositoryErrorWhenDeckIsMissing() {
        when(decks.findById(DECK_ID)).thenReturn(Optional.empty());

        DeckDetailView view = createView();
        enter(view);

        assertEquals("Deck tidak ditemukan.", find(view, Paragraph.class,
                paragraph -> "Deck tidak ditemukan.".equals(paragraph.getText())).getText());
    }

    private DeckDetailView createView() {
        DeckDetailView view = new DeckDetailView(
                decks, getCards, createCard, updateCard, deleteCard, generateAi, storage);
        UI.getCurrent().add(view);
        return view;
    }

    private void enter(DeckDetailView view) {
        BeforeEnterEvent event = mock(BeforeEnterEvent.class);
        when(event.getRouteParameters()).thenReturn(
                new RouteParameters(new RouteParam("deckId", DECK_ID)));
        view.beforeEnter(event);
    }

    private static Deck deck(String ownerId, boolean isPublic) {
        LocalDateTime now = LocalDateTime.now();
        return new Deck(DECK_ID, ownerId, "Deck", ScienceSubject.FISIKA, "Description",
                isPublic, now, now);
    }

    private static <T extends Component> T find(
            Component root, Class<T> type, Predicate<T> predicate) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(predicate)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Component not found: " + type.getSimpleName()));
    }

    private static <T extends Component> T findOrNull(
            Component root, Class<T> type, Predicate<T> predicate) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(predicate)
                .findFirst()
                .orElse(null);
    }

    private static Stream<Component> descendants(Component component) {
        return Stream.concat(Stream.of(component), component.getChildren().flatMap(DeckDetailViewTest::descendants));
    }
}
