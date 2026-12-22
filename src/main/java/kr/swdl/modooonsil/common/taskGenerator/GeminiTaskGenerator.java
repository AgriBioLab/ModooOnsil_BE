package kr.swdl.modooonsil.common.taskGenerator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class GeminiTaskGenerator implements TaskGenerator {

    private final RestClient restClient;
    private final String model;
    private final String prompt;
    private final JsonNode schema;

    public GeminiTaskGenerator(
            @Value("${gemini.api-url}") String apiUrl,
            @Value("${gemini.api-key}") String apiKey,
            @Value("${gemini.model}") String model,
            @Value("classpath:prompts/task-draft.txt") Resource prompt,
            @Value("classpath:prompts/task-draft-schema.json") Resource schema) throws IOException {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("x-goog-api-key", apiKey)
                .requestFactory(factory)
                .build();
        this.model = model;
        this.prompt = prompt.getContentAsString(StandardCharsets.UTF_8);
        this.schema = new ObjectMapper().readTree(schema.getContentAsString(StandardCharsets.UTF_8));
    }

    @Override
    public String generate(String text) {
        try {
            InteractionResponse response = restClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody(text))
                    .retrieve()
                    .body(InteractionResponse.class);
            return outputText(response);
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "AI 사용량이 많습니다. 잠시 후 다시 시도하거나 직접 입력하세요.", e);
        } catch (RestClientException e) {
            if (e.getMostSpecificCause() instanceof HttpTimeoutException) {
                throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,
                        "AI 응답이 늦어지고 있습니다. 다시 시도하거나 직접 입력하세요.", e);
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "AI 분석에 실패했습니다. 다시 시도하거나 직접 입력하세요.", e);
        }
    }

    private Map<String, Object> requestBody(String text) {
        return Map.of(
                "model", model,
                "system_instruction", prompt,
                "input", text,
                "response_format", Map.of("type", "text", "mime_type", "application/json", "schema", schema),
                // 기본값(true)이면 입력한 글이 구글에 저장된다.
                "store", false
        );
    }

    // steps에는 생각 과정도 섞여 있어 최종 답(model_output)만 꺼낸다.
    private String outputText(InteractionResponse response) {
        if (response == null || response.steps() == null) {
            throw emptyOutput();
        }
        return response.steps().stream()
                .filter(step -> "model_output".equals(step.type()) && step.content() != null)
                .flatMap(step -> step.content().stream())
                .filter(content -> "text".equals(content.type()) && content.text() != null)
                .map(Content::text)
                .findFirst()
                .orElseThrow(this::emptyOutput);
    }

    private ResponseStatusException emptyOutput() {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI 분석에 실패했습니다. 다시 시도하거나 직접 입력하세요.");
    }

    private record InteractionResponse(List<Step> steps) {
    }

    private record Step(String type, List<Content> content) {
    }

    private record Content(String type, String text) {
    }
}
