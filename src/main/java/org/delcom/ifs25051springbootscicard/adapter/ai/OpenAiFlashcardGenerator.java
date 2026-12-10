package org.delcom.ifs25051springbootscicard.adapter.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.gateway.FlashcardAiGenerator;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OpenAiFlashcardGenerator implements FlashcardAiGenerator {
    private static final String CONTENT_PROPERTY = "content";

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final HttpClient client;

    public OpenAiFlashcardGenerator(String apiKey, String baseUrl, String model) {
        this(apiKey, baseUrl, model,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build());
    }

    OpenAiFlashcardGenerator(String apiKey, String baseUrl, String model, HttpClient client) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.client = client;
    }

    @Override
    public List<GeneratedFlashcard> generate(String material, int count) {
        validateConfiguration();
        HttpRequest request = createRequest(material, count);
        try {
            HttpResponse<String> response = client.send(request,
                    HttpResponse.BodyHandlers.ofString());
            return parseResponse(response);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Permintaan ke layanan AI terhenti.", exception);
        } catch (IOException | RuntimeException exception) {
            if (exception instanceof IllegalStateException stateException) throw stateException;
            throw new IllegalStateException("Gagal menghubungi atau membaca respons layanan AI.", exception);
        }
    }

    private void validateConfiguration() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Fitur AI belum dikonfigurasi: OPENAI_KEY kosong.");
        }
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("Fitur AI belum dikonfigurasi: OPENAI_ENDPOINT kosong.");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalStateException("Fitur AI belum dikonfigurasi: OPENAI_MODEL kosong.");
        }
    }

    private HttpRequest createRequest(String material, int count) {
        JsonObject payload = new JsonObject();
        payload.addProperty("model", model);
        JsonArray messages = new JsonArray();
        JsonObject system = new JsonObject();
        system.addProperty("role", "system");
        system.addProperty(CONTENT_PROPERTY,
                "Buat flashcard sains dalam bahasa Indonesia. Balas hanya JSON array valid berisi objek dengan properti frontText, backText, hint, difficultyLevel (EASY, MEDIUM, HARD).");
        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty(CONTENT_PROPERTY,
                "Buat " + count + " flashcard berdasarkan materi berikut:\n" + material);
        messages.add(system);
        messages.add(user);
        payload.add("messages", messages);
        return HttpRequest.newBuilder(URI.create(baseUrl.replaceAll("/+$", "") + "/chat/completions"))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();
    }

    private static List<GeneratedFlashcard> parseResponse(HttpResponse<String> response) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Layanan AI merespons HTTP " + response.statusCode() + ".");
        }
        JsonObject responseJson = JsonParser.parseString(response.body()).getAsJsonObject();
        String content = responseJson.getAsJsonArray("choices").get(0).getAsJsonObject()
                .getAsJsonObject("message").get(CONTENT_PROPERTY).getAsString().trim();
        if (content.startsWith("```")) {
            content = content.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "");
        }
        JsonArray result = JsonParser.parseString(content).getAsJsonArray();
        List<GeneratedFlashcard> generated = new ArrayList<>();
        for (JsonElement element : result) {
            generated.add(parseFlashcard(element.getAsJsonObject()));
        }
        if (generated.isEmpty()) throw new IllegalStateException("Layanan AI tidak menghasilkan flashcard.");
        return List.copyOf(generated);
    }

    private static GeneratedFlashcard parseFlashcard(JsonObject card) {
        String hint = card.has("hint") && !card.get("hint").isJsonNull()
                ? card.get("hint").getAsString() : "";
        String difficulty = card.has("difficultyLevel")
                ? card.get("difficultyLevel").getAsString() : "MEDIUM";
        return new GeneratedFlashcard(required(card, "frontText"), required(card, "backText"),
                hint, difficulty(difficulty));
    }

    private static String required(JsonObject object, String key) {
        if (!object.has(key) || object.get(key).isJsonNull() || object.get(key).getAsString().isBlank()) {
            throw new IllegalStateException("Respons AI tidak memiliki properti " + key + ".");
        }
        return object.get(key).getAsString();
    }

    private static DifficultyLevel difficulty(String value) {
        try {
            return DifficultyLevel.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Respons AI memiliki nilai difficultyLevel yang tidak dikenal: " + value, exception);
        }
    }
}
