package org.delcom.ifs25051springbootscicard.adapter.ai;

import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.junit.jupiter.api.Test;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class OpenAiFlashcardGeneratorTest {
    @Test void sendsCompatibleRequestAndParsesGeneratedFlashcards() throws Exception {
        AtomicReference<String> authorization = new AtomicReference<>();
        AtomicReference<String> requestBody = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/chat/completions", exchange -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] response = """
                    {"choices":[{"message":{"content":"[{\\"frontText\\":\\"Apa itu fotosintesis?\\",\\"backText\\":\\"Proses tumbuhan mengubah cahaya menjadi energi kimia.\\",\\"hint\\":\\"Terjadi di kloroplas.\\",\\"difficultyLevel\\":\\"EASY\\"}]"}}]}
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        try {
            String endpoint = "http://127.0.0.1:" + server.getAddress().getPort() + "/api/v1/";
            var cards = new OpenAiFlashcardGenerator("test-key", endpoint, "gpt-5.6-luna")
                    .generate("Fotosintesis", 1);

            var request = JsonParser.parseString(requestBody.get()).getAsJsonObject();
            assertEquals("Bearer test-key", authorization.get());
            assertEquals("gpt-5.6-luna", request.get("model").getAsString());
            assertEquals(2, request.getAsJsonArray("messages").size());
            assertEquals(1, cards.size());
            assertEquals("Apa itu fotosintesis?", cards.get(0).frontText());
            assertEquals(DifficultyLevel.EASY, cards.get(0).difficultyLevel());
        } finally {
            server.stop(0);
        }
    }

    @Test void reportsMissingModelBeforeMakingRequest() {
        var generator = new OpenAiFlashcardGenerator("test-key", "http://localhost/v1", " ");

        var exception = assertThrows(IllegalStateException.class, () -> generator.generate("Fotosintesis", 1));

        assertTrue(exception.getMessage().contains("OPENAI_MODEL"));
    }
}
