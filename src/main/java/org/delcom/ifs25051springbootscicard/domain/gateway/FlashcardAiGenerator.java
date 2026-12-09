package org.delcom.ifs25051springbootscicard.domain.gateway;

import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import java.util.List;

public interface FlashcardAiGenerator {
    List<GeneratedFlashcard> generate(String material, int count);

    record GeneratedFlashcard(String frontText, String backText, String hint, DifficultyLevel difficultyLevel) {}
}
