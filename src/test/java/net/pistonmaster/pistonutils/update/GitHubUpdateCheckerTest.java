package net.pistonmaster.pistonutils.update;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GitHubUpdateCheckerTest {
    private HttpServer server;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private SemanticVersion check(String response) throws IOException {
        var bytes = response.getBytes(StandardCharsets.UTF_8);
        server.createContext("/latest", exchange -> {
            try (exchange) {
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
        });
        return new GitHubUpdateChecker().getVersion("http://127.0.0.1:" + server.getAddress().getPort() + "/latest");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "null", "{", "[]", "{}", "{\"tag_name\":null}", "{\"tag_name\":1}",
            "{\"tag_name\":{}}", "{\"tag_name\":[\"1.2.3\"]}", "{\"tag_name\":\"latest\"}",
            "{\"tag_name\":\"v1.2.3-rc.1\"}"})
    void reportsInvalidReleasesThroughTheCheckedErrorChannel(String response) {
        assertThrows(IOException.class, () -> check(response));
    }

    @Test
    void returnsTheReleaseVersionWithoutBuildMetadata() throws IOException {
        assertEquals(new SemanticVersion(2, 10, 0), check("{\"tag_name\":\"v2.10+ci.14\"}"));
    }
}
