package org.delcom.ifs25051springbootscicard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.ActiveProfiles;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ApplicationContextTest {
    @Value("${local.server.port}") private int port;
    private final HttpClient http = HttpClient.newHttpClient();

    @Test void applicationContextStartsWithTestDatabase() {
        // SpringBootTest context initialization is the assertion for this test.
    }

    @Test void loginRouteRespondsOverHttp() throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/login")).GET().build();
        assertEquals(200, http.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
    }
}
