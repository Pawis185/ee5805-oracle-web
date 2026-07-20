package ee5805.oracle.service;

import ee5805.oracle.config.AppConfig;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class AzureOpenAiService {
    private final HttpClient client;

    public AzureOpenAiService() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String complete(String systemPrompt, String userPrompt, int maxTokens)
            throws IOException, InterruptedException {
        JSONArray messages = new JSONArray()
                .put(new JSONObject().put("role", "system").put("content", systemPrompt))
                .put(new JSONObject().put("role", "user").put("content", userPrompt));
        JSONObject body = new JSONObject()
                .put("messages", messages)
                .put("temperature", 0.0)
                .put("max_tokens", maxTokens);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.azureEndpoint()))
                .timeout(Duration.ofSeconds(45))
                .header("Content-Type", "application/json")
                .header("api-key", AppConfig.azureApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                JSONObject json = new JSONObject(response.body());
                JSONArray choices = json.optJSONArray("choices");
                if (choices == null || choices.isEmpty()) {
                    throw new IOException("Azure OpenAI returned no choices");
                }
                String content = choices.getJSONObject(0).getJSONObject("message")
                        .optString("content", "").trim();
                if (content.isBlank()) {
                    throw new IOException("Azure OpenAI returned an empty message");
                }
                return content;
            }
            if ((status == 429 || status >= 500) && attempt < 2) {
                Thread.sleep(250L * (attempt + 1));
                continue;
            }
            throw new IOException("Azure OpenAI returned HTTP " + status);
        }
        throw new IOException("Azure OpenAI request failed after retries");
    }

    public static JSONObject parseJsonObject(String content) throws IOException {
        if (content == null || content.isBlank()) {
            throw new IOException("AI response was empty");
        }
        content = content.replaceFirst("^\\s*```(?:json)?\\s*", "")
                .replaceFirst("\\s*```\\s*$", "").trim();
        int start = content.indexOf('{');
        int end = content.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IOException("AI response did not contain a JSON object");
        }
        try {
            return new JSONObject(content.substring(start, end + 1));
        } catch (RuntimeException e) {
            throw new IOException("AI response contained invalid JSON", e);
        }
    }
}
