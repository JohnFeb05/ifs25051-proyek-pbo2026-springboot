package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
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
import org.delcom.ifs25051springbootscicard.domain.enums.ReviewRating;
import org.delcom.ifs25051springbootscicard.domain.enums.ScienceSubject;
import org.delcom.ifs25051springbootscicard.domain.repository.DeckRepository;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import org.delcom.ifs25051springbootscicard.framework.ui.MainLayout;
import org.delcom.ifs25051springbootscicard.framework.ui.component.ScienceFormulaRenderer;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.delcom.ifs25051springbootscicard.usecase.study.StartStudySessionUseCase;
import org.delcom.ifs25051springbootscicard.usecase.study.SubmitReviewUseCase;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Route(value = "study/:deckId", layout = MainLayout.class)
@PageTitle("Mode belajar | SciCard")
public class StudyView extends AuthenticatedView {
    private static final String METADATA_PILL_CLASS = "metadata-pill";
    private static final Pattern SOCIAL_STUDIES = Pattern.compile(
            "\\b(ips|sejarah|geografi|ekonomi|sosiologi|antropologi|politik|kewarganegaraan)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final List<Pattern> SCIENCE_METADATA_PATTERNS = List.of(
            Pattern.compile("(?<![\\p{L}\\d])[A-Z][A-Za-z0-9₀-₉]{0,60}(?:\\s{0,20}[=×÷+−*/^]\\s{0,20}[A-Za-z0-9₀-₉().]{1,60}){1,8}(?![\\p{L}])"),
            Pattern.compile("(?<![\\p{L}\\d])[A-Z][a-z]?[0-9₀-₉]+[A-Z][a-z]?[0-9₀-₉]*(?![\\p{L}])"),
            Pattern.compile("(?<![\\p{L}\\d])\\d++(?:[.,]\\d++)?\\s?(?:m/s(?:²|\\^2)?|km/h|°[CF]|[ΩAJNVWgLsm%])(?![\\p{L}])"),
            Pattern.compile("(?<![\\p{L}\\d])\\d++(?:[.,]\\d++)?\\s?(?:[ckm]m|[km]g|mL|mol|Pa|Hz)(?![\\p{L}])"),
            Pattern.compile("(?<![\\p{L}\\d])(?:m/s(?:²|\\^2)?|km/h|°[CF]|[ΩJNVW%])(?![\\p{L}])"),
            Pattern.compile("(?<![\\p{L}\\d])(?:[ckm]m|[km]g|mL|mol|Pa|Hz)(?![\\p{L}])"));
    private static final Pattern YEAR_METADATA = Pattern.compile("\\b(?:1\\d{3}|20\\d{2})\\b");
    private static final Pattern PERSON_METADATA = Pattern.compile(
            "(?iu)\\b(?:tokoh|presiden|raja|pahlawan|pemimpin)\\s*(?::|adalah|-)\\s*([^,.;\\n]+)");

    private final StartStudySessionUseCase start;
    private final SubmitReviewUseCase submit;
    private final UserRepository users;
    private final DeckRepository decks;
    private final VerticalLayout content = new VerticalLayout();
    private List<Flashcard> cards = List.of();
    private final Set<String> reviewedCards = new HashSet<>();
    private Div activeCardInner;
    private int index;
    private boolean flipped;
    private boolean socialStudies;

    public StudyView(StartStudySessionUseCase start, SubmitReviewUseCase submit, UserRepository users,
                     DeckRepository decks) {
        this.start = start;
        this.submit = submit;
        this.users = users;
        this.decks = decks;
        addClassName("page-shell");
        setWidthFull();
        content.setAlignItems(Alignment.CENTER);
        content.addClassName("study-board");
        add(content);
        Shortcuts.addShortcutListener(this, event -> flipCurrentCard(), Key.SPACE)
                .setBrowserDefaultAllowed(false);
        Shortcuts.addShortcutListener(this, event -> navigateCard(-1), Key.ARROW_LEFT)
                .setBrowserDefaultAllowed(false);
        Shortcuts.addShortcutListener(this, event -> navigateCard(1), Key.ARROW_RIGHT)
                .setBrowserDefaultAllowed(false);
    }

    @Override public void beforeEnter(BeforeEnterEvent event) {
        super.beforeEnter(event);
        if (user() == null) return;
        String deckId = event.getRouteParameters().get("deckId").orElse("");
        try {
            cards = start.due(user().id(), deckId);
            Deck deck = decks.findById(deckId)
                    .orElseThrow(() -> new IllegalArgumentException("Deck tidak ditemukan."));
            socialStudies = isSocialStudies(deck);
            content.getClassNames().set("category-social", socialStudies);
            content.getClassNames().set("category-science", !socialStudies);
            index = 0;
            reviewedCards.clear();
            renderCard(deckId);
        } catch (RuntimeException exception) {
            content.removeAll();
            content.add(new Paragraph(exception.getMessage()));
        }
    }

    private void renderCard(String deckId) {
        content.removeAll();
        activeCardInner = null;
        if (cards.isEmpty()) {
            content.add(new H2("Sesi belajar selesai"), new Paragraph("Tidak ada kartu jatuh tempo. Hebat!"),
                    new Button("Kembali ke deck", event -> getUI().ifPresent(ui -> ui.navigate("deck/" + deckId))));
            return;
        }
        if (reviewedCards.size() == cards.size()) {
            content.add(new H2("Sesi belajar selesai"), new Paragraph("Semua kartu selesai dipelajari. Hebat!"),
                    new Button("Kembali ke deck", event -> getUI().ifPresent(ui -> ui.navigate("deck/" + deckId))));
            return;
        }
        Flashcard card = cards.get(index);
        flipped = false;
        content.add(new H2("Belajar · Kartu " + (index + 1) + " / " + cards.size()));
        Div progress = new Div();
        progress.addClassName("learning-progress");
        progress.getElement().setAttribute("role", "progressbar");
        progress.getElement().setAttribute("aria-label", "Progres sesi belajar");
        progress.getElement().setAttribute("aria-valuemin", "0");
        progress.getElement().setAttribute("aria-valuemax", String.valueOf(cards.size()));
        progress.getElement().setAttribute("aria-valuenow", String.valueOf(reviewedCards.size()));
        Div progressFill = new Div();
        progressFill.addClassName("learning-progress-fill");
        progressFill.getStyle().set("width", (100.0 * reviewedCards.size() / cards.size()) + "%");
        progress.add(progressFill);
        content.add(progress);
        Div scene = new Div();
        scene.addClassName("flashcard-scene");
        Div inner = new Div();
        inner.addClassName("flashcard-inner");
        activeCardInner = inner;
        Div front = new Div(new ScienceFormulaRenderer(card.frontText()));
        front.addClassName("flashcard-face");
        Div back = new Div();
        back.addClassNames("flashcard-face", "flashcard-back");
        back.add(new ScienceFormulaRenderer(card.backText()));
        Div metadata = metadataFor(card.backText());
        if (metadata != null) back.add(metadata);
        inner.add(front, back);
        scene.add(inner);
        scene.addClickListener(event -> flipCurrentCard());
        content.add(scene);
        Button previous = new Button("← Sebelumnya", event -> navigateCard(-1));
        previous.setEnabled(index > 0);
        Button flip = new Button("Balik kartu · Spasi", event -> flipCurrentCard());
        Paragraph hintText = new Paragraph("Petunjuk: " + (card.hint() == null ? "" : card.hint()));
        hintText.setVisible(false);
        boolean hasHint = card.hint() != null && !card.hint().isBlank();
        Button hint = new Button("Lihat petunjuk",
                event -> hintText.setVisible(hasHint && !hintText.isVisible()));
        Button next = new Button("Berikutnya →", event -> navigateCard(1));
        next.setEnabled(index < cards.size() - 1);
        HorizontalLayout controls = new HorizontalLayout(previous, flip, hint, next);
        controls.addClassName("study-controls");
        content.add(controls);
        if (reviewedCards.contains(card.id())) {
            Span reviewed = new Span("Sudah dinilai");
            reviewed.addClassName(METADATA_PILL_CLASS);
            content.add(reviewed);
        }
        content.add(hintText);
        renderRatings(deckId);
    }

    private void flipCurrentCard() {
        if (activeCardInner == null) return;
        flipped = !flipped;
        activeCardInner.getClassNames().set("is-flipped", flipped);
        refreshRatings();
    }

    private void navigateCard(int offset) {
        int nextIndex = index + offset;
        if (nextIndex < 0 || nextIndex >= cards.size() || nextIndex == index) return;
        index = nextIndex;
        renderCard(routeDeckId());
    }

    private void refreshRatings() {
        boolean showRatings = flipped && !reviewedCards.contains(cards.get(index).id());
        content.getChildren()
                .filter(component -> "review-ratings".equals(component.getId().orElse(null)))
                .forEach(component -> component.setVisible(showRatings));
    }

    private void renderRatings(String deckId) {
        HorizontalLayout ratings = new HorizontalLayout();
        ratings.setId("review-ratings");
        ratings.setVisible(flipped && !reviewedCards.contains(cards.get(index).id()));
        ratings.add(new Button("Ulangi", event -> review(ReviewRating.AGAIN, deckId)),
                new Button("Sulit", event -> review(ReviewRating.HARD, deckId)),
                new Button("Mudah", event -> review(ReviewRating.EASY, deckId)));
        content.add(ratings);
    }

    private void review(ReviewRating rating, String deckId) {
        Flashcard card = cards.get(index);
        if (reviewedCards.contains(card.id())) return;
        try {
            submit.execute(user().id(), card.id(), rating);
            AuthSession.signIn(users.findById(user().id()).orElseThrow());
            reviewedCards.add(card.id());
            if (reviewedCards.size() < cards.size()) {
                for (int offset = 1; offset <= cards.size(); offset++) {
                    int nextIndex = (index + offset) % cards.size();
                    if (!reviewedCards.contains(cards.get(nextIndex).id())) {
                        index = nextIndex;
                        break;
                    }
                }
            }
            renderCard(deckId);
        } catch (RuntimeException exception) { Notification.show(exception.getMessage()); }
    }

    private String routeDeckId() {
        return getUI()
                .map(ui -> {
                    List<String> segments = java.util.Arrays.stream(
                                    ui.getInternals().getActiveViewLocation().getPath().split("/"))
                            .filter(segment -> !segment.isBlank())
                            .toList();
                    int studySegment = segments.indexOf("study");
                    if (studySegment < 0 || studySegment + 1 >= segments.size()) {
                        throw new IllegalStateException("Parameter deckId tidak ditemukan.");
                    }
                    return segments.get(studySegment + 1);
                })
                .orElseThrow(() -> new IllegalStateException("Tampilan belum terhubung ke UI."));
    }

    private Div metadataFor(String text) {
        Div metadata = new Div();
        metadata.addClassName("flashcard-metadata");
        if (socialStudies) {
            Matcher year = YEAR_METADATA.matcher(text);
            if (year.find()) metadata.add(metadataBadge("Tahun · " + year.group(), METADATA_PILL_CLASS));
            Matcher person = PERSON_METADATA.matcher(text);
            if (person.find()) {
                String name = person.group(1).trim();
                if (!name.isEmpty()) metadata.add(metadataBadge("Tokoh · " + name, METADATA_PILL_CLASS));
            }
        } else {
            for (String value : findScienceMetadata(text)) {
                metadata.add(metadataBadge(value, "metadata-monospace"));
            }
        }
        return metadata.getComponentCount() == 0 ? null : metadata;
    }

    private Span metadataBadge(String text, String className) {
        Span badge = new Span(text);
        badge.addClassName(className);
        return badge;
    }

    private static List<String> findScienceMetadata(String text) {
        List<MetadataPatternMatcher> matchers = SCIENCE_METADATA_PATTERNS.stream()
                .map(pattern -> new MetadataPatternMatcher(pattern, text))
                .toList();
        List<String> values = new ArrayList<>(3);
        int lastEnd = 0;
        while (values.size() < 3) {
            MetadataPatternMatcher next = null;
            for (MetadataPatternMatcher matcher : matchers) {
                matcher.advancePast(lastEnd);
                if (matcher.found() && (next == null || matcher.start() < next.start())) {
                    next = matcher;
                }
            }
            if (next == null) break;
            values.add(next.value().trim());
            lastEnd = next.end();
        }
        return values;
    }

    private record MetadataMatch(int start, int end, String value) {}

    private static final class MetadataPatternMatcher {
        private final Matcher matcher;
        private MetadataMatch current;

        private MetadataPatternMatcher(Pattern pattern, String text) {
            matcher = pattern.matcher(text);
            advance();
        }

        private void advancePast(int position) {
            while (current != null && current.start() < position) advance();
        }

        private void advance() {
            current = matcher.find()
                    ? new MetadataMatch(matcher.start(), matcher.end(), matcher.group())
                    : null;
        }

        private boolean found() {
            return current != null;
        }

        private int start() {
            return current.start();
        }

        private int end() {
            return current.end();
        }

        private String value() {
            return current.value();
        }
    }

    private boolean isSocialStudies(Deck deck) {
        if (deck.subject() != ScienceSubject.UMUM) return false;
        String details = deck.title() + " " + (deck.description() == null ? "" : deck.description());
        return SOCIAL_STUDIES.matcher(details).find();
    }
}
