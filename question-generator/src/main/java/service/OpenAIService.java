package service;

import com.example.question_generator.model.QuestionResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Service
public class OpenAIService {
    // ✅ Option 1 (secure): use env variable
    private static final String OPENAI_API_KEY = System.getenv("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");

    // ✅ Option 2 (for local testing): uncomment and paste key directly
    // private static final String OPENAI_API_KEY = "sk-proj-...";

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private final ObjectMapper mapper = new ObjectMapper();

    public QuestionResponse generateQuestions(String topic, String difficulty, int count)
            throws IOException, InterruptedException {

        if (OPENAI_API_KEY == null || OPENAI_API_KEY.isBlank()) {
            throw new IllegalStateException("❌ OPENAI_API_KEY is not set. Please set it in env variables or hardcode for testing.");
        }

        String system = "You are a helpful assistant that generates clear, concise quiz questions. Respond with numbered list only.";
        String user = String.format("Generate %d %s-level quiz questions about '%s'. Return as a numbered list, each question on its own line.", count, difficulty, topic);

        // Build request JSON
        String requestBody = mapper.createObjectNode()
                .put("model", "gpt-4o-mini")
                .set("messages", mapper.createArrayNode()
                        .add(mapper.createObjectNode().put("role", "system").put("content", system))
                        .add(mapper.createObjectNode().put("role", "user").put("content", user)))
                .put("max_tokens", 600)
                .toString();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OPENAI_URL))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + OPENAI_API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() / 100 != 2) {
            throw new IOException("OpenAI API error: " + response.statusCode() + " - " + response.body());
        }

        // ✅ Parse JSON response
        JsonNode jsonNode = mapper.readTree(response.body());
        String content = jsonNode
                .path("choices").get(0)
                .path("message")
                .path("content")
                .asText();

        // Split by new lines for each question
        List<String> questions = Arrays.stream(content.split("\\n"))
                .map(line -> line.replaceFirst("^\\d+\\.\\s*", "")) // remove numbering
                .filter(line -> !line.isBlank())
                .toList();

        return new QuestionResponse();
    }
}
