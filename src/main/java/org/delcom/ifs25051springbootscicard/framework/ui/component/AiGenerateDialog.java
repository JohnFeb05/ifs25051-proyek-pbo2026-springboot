package org.delcom.ifs25051springbootscicard.framework.ui.component;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.gateway.FlashcardAiGenerator;
import org.delcom.ifs25051springbootscicard.usecase.flashcard.GenerateAiFlashcardsUseCase;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AiGenerateDialog extends Dialog {
    public AiGenerateDialog(GenerateAiFlashcardsUseCase useCase,
                            Consumer<List<FlashcardAiGenerator.GeneratedFlashcard>> onSave) {
        setHeaderTitle("Generator flashcard AI");
        setWidth("min(95vw, 900px)");
        TextArea material = new TextArea("Materi sains");
        material.setWidthFull();
        material.setMinHeight("140px");
        IntegerField count = new IntegerField("Jumlah kartu");
        count.setValue(5);
        count.setMin(1);
        count.setMax(30);
        List<FlashcardAiGenerator.GeneratedFlashcard> preview = new ArrayList<>();
        Grid<FlashcardAiGenerator.GeneratedFlashcard> grid = new Grid<>();
        grid.addColumn(FlashcardAiGenerator.GeneratedFlashcard::frontText).setHeader("Pertanyaan").setAutoWidth(true).setFlexGrow(2);
        grid.addColumn(FlashcardAiGenerator.GeneratedFlashcard::backText).setHeader("Jawaban").setAutoWidth(true).setFlexGrow(2);
        grid.addColumn(card -> card.difficultyLevel().name()).setHeader("Kesulitan");
        grid.addComponentColumn(card -> new Button("Edit", event -> editCard(card, preview, grid))).setHeader("Ubah");
        grid.addComponentColumn(card -> new Button("Hapus", event -> {
            preview.remove(card);
            grid.setItems(preview);
        })).setHeader("Aksi");
        Button generate = new Button("Buat preview", event -> {
            try {
                preview.clear();
                preview.addAll(useCase.preview(material.getValue(), count.getValue() == null ? 5 : count.getValue()));
                grid.setItems(preview);
            } catch (RuntimeException exception) {
                Notification.show(exception.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });
        Button save = new Button("Simpan semua", event -> {
            if (preview.isEmpty()) {
                Notification.show("Buat preview terlebih dahulu.");
                return;
            }
            onSave.accept(List.copyOf(preview));
            close();
        });
        Button cancel = new Button("Tutup", event -> close());
        add(material, count, generate, grid);
        getFooter().add(cancel, save);
    }

    private void editCard(FlashcardAiGenerator.GeneratedFlashcard card,
                          List<FlashcardAiGenerator.GeneratedFlashcard> preview,
                          Grid<FlashcardAiGenerator.GeneratedFlashcard> grid) {
        int index = preview.indexOf(card);
        TextField front = new TextField("Pertanyaan");
        front.setWidthFull();
        front.setValue(card.frontText());
        TextArea back = new TextArea("Jawaban");
        back.setWidthFull();
        back.setValue(card.backText());
        TextArea hint = new TextArea("Petunjuk");
        hint.setWidthFull();
        hint.setValue(card.hint() == null ? "" : card.hint());
        ComboBox<DifficultyLevel> difficulty = new ComboBox<>("Kesulitan");
        difficulty.setItems(DifficultyLevel.values());
        difficulty.setValue(card.difficultyLevel());
        Dialog editor = new Dialog();
        editor.setHeaderTitle("Edit preview");
        editor.add(front, back, hint, difficulty);
        editor.getFooter().add(new Button("Batal", event -> editor.close()),
                new Button("Simpan perubahan", event -> {
                    if (front.isEmpty() || back.isEmpty()) {
                        Notification.show("Pertanyaan dan jawaban wajib diisi.");
                        return;
                    }
                    preview.set(index, new FlashcardAiGenerator.GeneratedFlashcard(front.getValue(),
                            back.getValue(), hint.getValue(), difficulty.getValue()));
                    grid.setItems(preview);
                    editor.close();
                }));
        editor.open();
    }
}
