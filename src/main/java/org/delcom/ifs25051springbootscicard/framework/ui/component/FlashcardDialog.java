package org.delcom.ifs25051springbootscicard.framework.ui.component;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import org.delcom.ifs25051springbootscicard.domain.entity.Flashcard;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import java.io.InputStream;
import java.util.function.Consumer;

public class FlashcardDialog extends Dialog {
    public record FormData(String front, String back, String hint, DifficultyLevel difficulty,
                           InputStream image, String imageFilename, String existingImagePath) {}

    public FlashcardDialog(Flashcard card, Consumer<FormData> onSave) {
        setHeaderTitle(card == null ? "Tambah flashcard" : "Edit flashcard");
        setWidth("min(92vw, 650px)");
        TextArea front = new TextArea("Sisi depan / pertanyaan");
        front.setWidthFull();
        front.setValue(card == null ? "" : card.frontText());
        TextArea back = new TextArea("Sisi belakang / penjelasan");
        back.setWidthFull();
        back.setValue(card == null ? "" : card.backText());
        TextArea hint = new TextArea("Petunjuk (opsional)");
        hint.setWidthFull();
        hint.setValue(card == null || card.hint() == null ? "" : card.hint());
        ComboBox<DifficultyLevel> difficulty = new ComboBox<>("Kesulitan");
        difficulty.setItems(DifficultyLevel.values());
        difficulty.setItemLabelGenerator(level -> switch (level) {
            case EASY -> "Mudah";
            case MEDIUM -> "Sedang";
            case HARD -> "Sulit";
        });
        difficulty.setValue(card == null ? DifficultyLevel.MEDIUM : card.difficultyLevel());
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/webp", ".png", ".jpg", ".jpeg", ".webp");
        upload.setMaxFileSize(10 * 1024 * 1024);
        Paragraph currentImage = new Paragraph(card != null && card.imagePath() != null
                ? "Gambar saat ini akan dipertahankan jika unggahan baru dikosongkan." : "Unggah diagram (opsional).");
        Button save = new Button("Simpan", event -> {
            if (front.isEmpty() || back.isEmpty()) {
                front.setInvalid(true);
                back.setInvalid(true);
                return;
            }
            InputStream input = buffer.getFileData() == null ? null : buffer.getInputStream();
            onSave.accept(new FormData(front.getValue(), back.getValue(), hint.getValue(), difficulty.getValue(),
                    input, buffer.getFileName(), card == null ? null : card.imagePath()));
            close();
        });
        Button cancel = new Button("Batal", event -> close());
        add(front, back, hint, difficulty, currentImage, upload);
        getFooter().add(cancel, save);
    }
}
