package kr.swdl.modooonsil.common.taskGenerator;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeminiTaskGeneratorTest {
    private HttpServer server;
    private int status = 200;
    private String responseBody;
    private String requestBody;
    private String apiKeyHeader;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            apiKeyHeader = exchange.getRequestHeaders().getFirst("x-goog-api-key");
            requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] body = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void 정해진_형식으로_요청하고_최종_답만_꺼낸다() throws IOException {
        responseBody = """
                {"status":"completed","steps":[{"type":"thought","signature":"x"},
                {"type":"model_output","content":[{"type":"text","text":"{\\"tasks\\":[]}"}]}]}
                """;

        assertThat(generator().generate("양액 관수함")).isEqualTo("{\"tasks\":[]}");

        JsonNode request = new ObjectMapper().readTree(requestBody);
        assertThat(apiKeyHeader).isEqualTo("test-key");
        assertThat(request.path("model").asString()).isEqualTo("test-model");
        assertThat(request.path("input").asString()).isEqualTo("양액 관수함");
        assertThat(request.path("system_instruction").asString()).contains("재배일지");
        assertThat(request.path("store").asBoolean()).isFalse();
        assertThat(request.path("response_format").path("mime_type").asString()).isEqualTo("application/json");
        assertThat(request.path("response_format").path("schema").path("type").asString()).isEqualTo("object");
    }

    @Test
    void 호출_한도를_넘으면_429() throws IOException {
        status = 429;
        responseBody = "{}";
        assertStatus(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void Gemini_오류나_빈_응답이면_502() throws IOException {
        responseBody = "{\"steps\":[]}";
        assertStatus(HttpStatus.BAD_GATEWAY);
        status = 500;
        assertStatus(HttpStatus.BAD_GATEWAY);
    }

    private void assertStatus(HttpStatus expected) throws IOException {
        GeminiTaskGenerator generator = generator();
        assertThatThrownBy(() -> generator.generate("양액 관수함"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }

    private GeminiTaskGenerator generator() throws IOException {
        return new GeminiTaskGenerator("http://localhost:" + server.getAddress().getPort(), "test-key", "test-model",
                new ClassPathResource("prompts/task-draft.txt"), new ClassPathResource("prompts/task-draft-schema.json"));
    }
}
