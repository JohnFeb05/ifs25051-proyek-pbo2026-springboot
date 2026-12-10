package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.github.mvysny.kaributesting.v10.ButtonKt;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.delcom.ifs25051springbootscicard.usecase.study.GenerateQuizUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuizViewTest {
    private static final String DECK_ID = "deck-1";
    private static final User USER = new User(
            "user-1", "Test User", "test@example.com", "test", "hash", Role.USER,
            null, 0, LocalDate.now(), LocalDateTime.now());

    private GenerateQuizUseCase quiz;

    @BeforeEach
    void setUp() {
        MockVaadin.setup();
        AuthSession.signIn(USER);
        quiz = mock(GenerateQuizUseCase.class);
    }

    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    void recordsScoreAndListsWrongAnswersAfterQuiz() {
        var first = new GenerateQuizUseCase.QuizQuestion(
                "card-1", "Question 1", "Answer 1", List.of("Answer 1", "Other"));
        var second = new GenerateQuizUseCase.QuizQuestion(
                "card-2", "Question 2", "Answer 2", List.of("Wrong", "Answer 2"));
        when(quiz.execute(USER.id(), DECK_ID)).thenReturn(List.of(first, second));

        QuizView view = createView();
        enter(view);

        ButtonKt._click(find(view, Button.class, button -> "Answer 1".equals(button.getText())));
        ButtonKt._click(find(view, Button.class, button -> "Wrong".equals(button.getText())));

        assertEquals("Hasil kuis", find(view, H2.class,
                heading -> "Hasil kuis".equals(heading.getText())).getText());
        assertEquals("Skor: 1 / 2", find(view, H3.class,
                heading -> "Skor: 1 / 2".equals(heading.getText())).getText());
        assertEquals("Question 2 — Jawaban: Answer 2", find(view, Paragraph.class,
                paragraph -> paragraph.getText().startsWith("Question 2")).getText());
    }

    @Test
    void rendersEmptyQuizAndDisplaysLoadErrors() {
        when(quiz.execute(USER.id(), DECK_ID)).thenReturn(List.of());
        QuizView emptyView = createView();
        enter(emptyView);
        assertEquals("Deck belum memiliki flashcard.", find(emptyView, H2.class,
                heading -> "Deck belum memiliki flashcard.".equals(heading.getText())).getText());

        when(quiz.execute(USER.id(), DECK_ID)).thenThrow(new IllegalStateException("Gagal memuat kuis."));
        QuizView failedView = createView();
        enter(failedView);
        assertEquals("Gagal memuat kuis.", find(failedView, Paragraph.class,
                paragraph -> "Gagal memuat kuis.".equals(paragraph.getText())).getText());
    }

    private QuizView createView() {
        QuizView view = new QuizView(quiz);
        UI.getCurrent().add(view);
        return view;
    }

    private void enter(QuizView view) {
        BeforeEnterEvent event = mock(BeforeEnterEvent.class);
        when(event.getRouteParameters()).thenReturn(
                new RouteParameters(new RouteParam("deckId", DECK_ID)));
        view.beforeEnter(event);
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
        return Stream.concat(Stream.of(component), component.getChildren().flatMap(QuizViewTest::descendants));
    }
}
