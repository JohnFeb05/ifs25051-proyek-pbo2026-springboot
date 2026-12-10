package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.github.mvysny.kaributesting.v10.ButtonKt;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.Location;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import org.delcom.ifs25051springbootscicard.domain.entity.Deck;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.enums.ReviewRating;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.delcom.ifs25051springbootscicard.usecase.study.StartStudySessionUseCase;
import org.delcom.ifs25051springbootscicard.usecase.study.SubmitReviewUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudyViewTest {
    private static final String DECK_ID = "deck-1";
    private static final User USER = new User(
            "user-1", "Test User", "test@example.com", "test", "hash", Role.USER,
            null, 0, LocalDate.now(), LocalDateTime.now());

    private StartStudySessionUseCase start;
    private SubmitReviewUseCase submit;
    private UserRepository users;
    private DeckRepository decks;

    @BeforeEach
    void setUp() {
        MockVaadin.setup();
        AuthSession.signIn(USER);
        start = mock(StartStudySessionUseCase.class);
        submit = mock(SubmitReviewUseCase.class);
        users = mock(UserRepository.class);
        decks = mock(DeckRepository.class);
    }

    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    void rendersSocialStudiesMetadataAndSupportsHintFlipAndReview() {
        Deck deck = deck("Sejarah Indonesia", ScienceSubject.UMUM);
        Flashcard card = card("Tokoh: Soekarno, tahun 1945", "Petunjuk singkat");
        prepare(deck, List.of(card));
        when(users.findById(USER.id())).thenReturn(Optional.of(USER));

        StudyView view = createView();
        enter(view);

        assertTrue(find(view, Span.class, span -> span.getText().startsWith("Tahun · 1945")) != null);
        assertTrue(find(view, Span.class, span -> span.getText().startsWith("Tokoh · Soekarno")) != null);

        Button hint = find(view, Button.class, button -> "Lihat petunjuk".equals(button.getText()));
        ButtonKt._click(hint);
        Paragraph hintText = find(view, Paragraph.class, paragraph -> paragraph.getText().startsWith("Petunjuk:"));
        assertTrue(hintText.isVisible());

        Button flip = find(view, Button.class, button -> button.getText().startsWith("Balik kartu"));
        ButtonKt._click(flip);
        HorizontalLayout ratings = find(view, HorizontalLayout.class,
                layout -> "review-ratings".equals(layout.getId().orElse(null)));
        assertTrue(ratings.isVisible());

        Button easy = find(ratings, Button.class, button -> "Mudah".equals(button.getText()));
        ButtonKt._click(easy);

        verify(submit).execute(USER.id(), card.id(), ReviewRating.EASY);
        assertEquals("Sesi belajar selesai", find(view, H2.class,
                heading -> "Sesi belajar selesai".equals(heading.getText())).getText());
    }

    @Test
    void rendersScienceMetadataAndEmptySessionState() {
        Deck scienceDeck = deck("Fisika", ScienceSubject.FISIKA);
        prepare(scienceDeck, List.of(card("H2O moves at 5 m/s and 20°C.", null)));

        StudyView scienceView = createView();
        enter(scienceView);

        assertTrue(find(scienceView, Span.class, span -> "5 m/s".equals(span.getText())) != null);
        assertTrue(find(scienceView, Span.class, span -> "20°C".equals(span.getText())) != null);

        prepare(scienceDeck, List.of());
        StudyView emptyView = createView();
        enter(emptyView);

        assertEquals("Sesi belajar selesai", find(emptyView, H2.class,
                heading -> "Sesi belajar selesai".equals(heading.getText())).getText());
    }

    @Test
    void displaysFailureWhenLoadingStudySessionThrows() {
        when(start.due(USER.id(), DECK_ID)).thenThrow(new IllegalStateException("Gagal memuat sesi."));

        StudyView view = createView();
        enter(view);

        assertTrue(find(view, Paragraph.class,
                paragraph -> "Gagal memuat sesi.".equals(paragraph.getText())) != null);
    }

    @Test
    void navigatesCardsAndShowsReviewedState() {
        Deck deck = deck("Fisika", ScienceSubject.FISIKA);
        Flashcard first = card("Answer one", null);
        Flashcard second = card("Answer two", null);
        prepare(deck, List.of(first, second));
        when(users.findById(USER.id())).thenReturn(Optional.of(USER));

        StudyView view = createView();
        enter(view);
        ReflectionTestUtils.setField(
                UI.getCurrent().getInternals(), "viewLocation", new Location("study/" + DECK_ID));

        ButtonKt._click(find(view, Button.class, button -> "Berikutnya →".equals(button.getText())));
        assertEquals("Belajar · Kartu 2 / 2", find(view, H2.class,
                heading -> "Belajar · Kartu 2 / 2".equals(heading.getText())).getText());

        ButtonKt._click(find(view, Button.class,
                button -> "← Sebelumnya".equals(button.getText())));
        ButtonKt._click(find(view, Button.class,
                button -> button.getText().startsWith("Balik kartu")));
        ButtonKt._click(find(view, Button.class, button -> "Mudah".equals(button.getText())));
        ButtonKt._click(find(view, Button.class,
                button -> "← Sebelumnya".equals(button.getText())));
        assertNotNull(find(view, Span.class, span -> "Sudah dinilai".equals(span.getText())));

        ButtonKt._click(find(view, Button.class, button -> "Berikutnya →".equals(button.getText())));
        ButtonKt._click(find(view, Button.class,
                button -> button.getText().startsWith("Balik kartu")));
        ButtonKt._click(find(view, Button.class, button -> "Mudah".equals(button.getText())));

        verify(submit, times(2)).execute(eq(USER.id()), anyString(), eq(ReviewRating.EASY));
        assertEquals("Sesi belajar selesai", find(view, H2.class,
                heading -> "Sesi belajar selesai".equals(heading.getText())).getText());
    }

    private StudyView createView() {
        StudyView view = new StudyView(start, submit, users, decks);
        UI.getCurrent().add(view);
        return view;
    }

    private void enter(StudyView view) {
        BeforeEnterEvent event = mock(BeforeEnterEvent.class);
        when(event.getRouteParameters()).thenReturn(
                new RouteParameters(new RouteParam("deckId", DECK_ID)));
        view.beforeEnter(event);
    }

    private void prepare(Deck deck, List<Flashcard> cards) {
        when(start.due(USER.id(), DECK_ID)).thenReturn(cards);
        when(decks.findById(DECK_ID)).thenReturn(Optional.of(deck));
    }

    private static Deck deck(String title, ScienceSubject subject) {
        LocalDateTime now = LocalDateTime.now();
        return new Deck(DECK_ID, USER.id(), title, subject, null, false, now, now);
    }

    private static Flashcard card(String back, String hint) {
        return Flashcard.create(DECK_ID, "Question", back, hint, null, DifficultyLevel.EASY);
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

    private static Stream<Component> descendants(Component component) {
        return Stream.concat(Stream.of(component), component.getChildren().flatMap(StudyViewTest::descendants));
    }
}
