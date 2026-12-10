package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25051springbootscicard.framework.ui.MainLayout;
import org.delcom.ifs25051springbootscicard.usecase.study.GenerateQuizUseCase;
import java.util.ArrayList;
import java.util.List;

@Route(value = "quiz/:deckId", layout = MainLayout.class)
@PageTitle("Kuis | SciCard")
public class QuizView extends AuthenticatedView {
    private final GenerateQuizUseCase quiz;
    private final VerticalLayout content = new VerticalLayout();
    private List<GenerateQuizUseCase.QuizQuestion> questions = List.of();
    private final List<GenerateQuizUseCase.QuizQuestion> wrong = new ArrayList<>();
    private int index;
    private int score;

    public QuizView(GenerateQuizUseCase quiz) {
        this.quiz = quiz;
        addClassName("page-shell");
        setWidthFull();
        content.addClassName("quiz-board");
        add(content);
    }

    @Override public void beforeEnter(BeforeEnterEvent event) {
        super.beforeEnter(event);
        if (user() == null) return;
        String deckId = event.getRouteParameters().get("deckId").orElse("");
        try {
            questions = quiz.execute(user().id(), deckId);
            wrong.clear();
            index = 0;
            score = 0;
            renderQuestion(deckId);
        } catch (RuntimeException exception) {
            content.removeAll();
            content.add(new Paragraph(exception.getMessage()));
        }
    }

    private void renderQuestion(String deckId) {
        content.removeAll();
        if (questions.isEmpty()) {
            content.add(new H2("Deck belum memiliki flashcard."));
            return;
        }
        if (index >= questions.size()) {
            content.add(new H2("Hasil kuis"), new H3("Skor: " + score + " / " + questions.size()));
            if (wrong.isEmpty()) content.add(new Paragraph("Semua jawaban benar. Mantap!"));
            else {
                content.add(new H3("Soal yang perlu dipelajari lagi"));
                wrong.forEach(item -> content.add(new Paragraph(item.question() + " — Jawaban: " + item.correctAnswer())));
            }
            content.add(new Button("Kembali ke deck", event -> getUI().ifPresent(ui -> ui.navigate("deck/" + deckId))));
            return;
        }
        var question = questions.get(index);
        content.add(new H2("Kuis · " + (index + 1) + " / " + questions.size()));
        Div progress = new Div();
        progress.addClassName("learning-progress");
        progress.getElement().setAttribute("role", "progressbar");
        progress.getElement().setAttribute("aria-label", "Progres kuis");
        progress.getElement().setAttribute("aria-valuemin", "0");
        progress.getElement().setAttribute("aria-valuemax", String.valueOf(questions.size()));
        progress.getElement().setAttribute("aria-valuenow", String.valueOf(index + 1));
        Div progressFill = new Div();
        progressFill.addClassName("learning-progress-fill");
        progressFill.getStyle().set("width", (100.0 * (index + 1) / questions.size()) + "%");
        progress.add(progressFill);
        content.add(progress, new H3(question.question()));
        question.options().forEach(answer -> {
            Button option = new Button(answer, event -> {
                if (answer.equals(question.correctAnswer())) score++;
                else wrong.add(question);
                index++;
                renderQuestion(deckId);
            });
            option.addClassName("quiz-answer");
            content.add(option);
        });
    }
}
