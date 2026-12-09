package org.delcom.ifs25051springbootscicard.adapter.ai;

import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25051springbootscicard.domain.enums.DifficultyLevel;
import org.delcom.ifs25051springbootscicard.domain.gateway.FlashcardAiGenerator;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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

    @Test
    void parsesFencedJsonWithOptionalFieldsAndDefaults() throws Exception {
        String cardsJson = """
                ```json
                [{"frontText":"Apa itu atom?","backText":"Unit materi"},
                 {"frontText":"Apa itu sel?","backText":"Unit kehidupan","hint":null,"difficultyLevel":"hard"}]
                ```
                """;

        List<FlashcardAiGenerator.GeneratedFlashcard> cards = generateWithResponse(
                200, response(cardsJson));

        assertEquals(2, cards.size());
        assertEquals("", cards.get(0).hint());
        assertEquals(DifficultyLevel.MEDIUM, cards.get(0).difficultyLevel());
        assertEquals("", cards.get(1).hint());
        assertEquals(DifficultyLevel.HARD, cards.get(1).difficultyLevel());
    }

    @Test
    void validatesEveryRequiredConfigurationValue() {
        assertConfigurationError(null, "http://localhost/v1", "model", "OPENAI_KEY");
        assertConfigurationError(" ", "http://localhost/v1", "model", "OPENAI_KEY");
        assertConfigurationError("key", null, "model", "OPENAI_ENDPOINT");
        assertConfigurationError("key", " ", "model", "OPENAI_ENDPOINT");
        assertConfigurationError("key", "http://localhost/v1", null, "OPENAI_MODEL");
        assertConfigurationError("key", "http://localhost/v1", " ", "OPENAI_MODEL");
    }

    @Test
    void surfacesHttpAndMalformedResponseErrors() throws Exception {
        var clientError = assertThrows(IllegalStateException.class,
                () -> generatorWithResponse(199, "{}").generate("material", 1));
        assertTrue(clientError.getMessage().contains("HTTP 199"));
        var httpException = assertThrows(IllegalStateException.class,
                () -> generateWithResponse(403, "{}"));
        assertTrue(httpException.getMessage().contains("HTTP 403"));

        assertThrows(IllegalStateException.class,
                () -> generateWithResponse(200, response("[]")));
        assertThrows(IllegalStateException.class,
                () -> generateWithResponse(200, response("""
                        [{"backText":"answer"}]
                        """)));
        assertThrows(IllegalStateException.class,
                () -> generateWithResponse(200, response("""
                        [{"frontText":" ", "backText":"answer"}]
                        """)));
        assertThrows(IllegalStateException.class,
                () -> generateWithResponse(200, response("""
                        [{"frontText":"question"}]
                        """)));
        assertThrows(IllegalStateException.class,
                () -> generateWithResponse(200, response("""
                        [{"frontText":"question", "backText":null}]
                        """)));
        assertThrows(IllegalStateException.class,
                () -> generateWithResponse(200, response("""
                        [{"frontText":"question", "backText":"answer","difficultyLevel":"UNKNOWN"}]
                        """)));
        assertThrows(IllegalStateException.class,
                () -> generateWithResponse(200, response("not json")));
        assertThrows(IllegalStateException.class,
                () -> generateWithResponse(200, "not json"));
    }

    @Test
    void wrapsConnectionErrorsAndRestoresInterruptStatus() throws Exception {
        HttpClient ioClient = mock(HttpClient.class);
        when(ioClient.<String>send(any(HttpRequest.class), any())).thenThrow(new IOException("offline"));
        var unreachable = new OpenAiFlashcardGenerator("key", "http://127.0.0.1", "model", ioClient);
        var ioException = assertThrows(IllegalStateException.class,
                () -> unreachable.generate("material", 1));
        assertTrue(ioException.getMessage().contains("Gagal menghubungi"));

        HttpClient interruptedClient = mock(HttpClient.class);
        when(interruptedClient.<String>send(any(HttpRequest.class), any())).thenThrow(new InterruptedException());
        try {
            var generator = new OpenAiFlashcardGenerator("key", "http://127.0.0.1", "model", interruptedClient);
            var exception = assertThrows(IllegalStateException.class,
                    () -> generator.generate("material", 1));
            assertTrue(exception.getMessage().contains("terhenti"));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    private static OpenAiFlashcardGenerator generatorWithResponse(int status, String body) throws Exception {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(status);
        when(response.body()).thenReturn(body);
        HttpClient client = mock(HttpClient.class);
        when(client.<String>send(any(HttpRequest.class), any())).thenReturn(response);
        return new OpenAiFlashcardGenerator("test-key", "http://localhost/v1", "test-model", client);
    }

    private static void assertConfigurationError(String apiKey, String endpoint, String model, String expected) {
        var generator = new OpenAiFlashcardGenerator(apiKey, endpoint, model);
        var exception = assertThrows(IllegalStateException.class, () -> generator.generate("material", 1));
        assertTrue(exception.getMessage().contains(expected));
    }

    private static List<FlashcardAiGenerator.GeneratedFlashcard> generateWithResponse(
            int status, String responseBody) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            byte[] response = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        try {
            String endpoint = "http://127.0.0.1:" + server.getAddress().getPort() + "/v1";
            return new OpenAiFlashcardGenerator("test-key", endpoint, "test-model").generate("material", 2);
        } finally {
            server.stop(0);
        }
    }

    private static String response(String content) {
        return "{\"choices\":[{\"message\":{\"content\":"
                + new com.google.gson.JsonPrimitive(content)
                + "}}]}";
    }
}
