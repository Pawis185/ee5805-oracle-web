package ee5805.tblapi;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Make sure to update the dependency in pom.xml
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * TblApi sends a request to an Azure OpenAI API to generate a concise BaZi (八字)
 * for a specified date and time using a chat completion model.
 */
public class TblApi {

    // User prompt sent to the API. 
    private static final String QUERY  = "Give the 八字 characters for 1 January 2001, 03:00 AM";

    // Get a more concise answer.
    private static final String QUERY2 = "Give only the 八字 characters for 1 January 2001, 03:00 AM";

    // NOTE: You will be given a valid API key during class. Do not hardcode your personal key in production code.
    private static final String API_KEY = System.getenv("AZURE_OPENAI_API_KEY");

    // Azure OpenAI endpoint URL for sending chat completion requests
    private static final String ENDPOINT =
        "https://apim-aoai-eas-dev02.azure-api.net/ted-auseas/openai/deployments/gpt4o/chat/completions?api-version=2024-03-01-preview";

    public static void main(String[] args) {
        try {
            // Call the sendRequest method with the user query and receive the API's JSON response
            String response = sendRequest(QUERY2);

            // Extract the BaZi content (assistant's reply) from the JSON response
            String bazi = extractContentFromResponse(response);

            // Print the result to the console
            System.out.println("BaZi:\n" + bazi);

        } catch (IOException | InterruptedException e) {
            System.err.println("Error during API request: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sends a POST request to the Azure OpenAI API with the user's BaZi query.
     * 
     * @param userPrompt the input message for the assistant
     * @return the raw JSON response from the API as a String
     */
    public static String sendRequest(String userPrompt) throws IOException, InterruptedException {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IllegalStateException("Set AZURE_OPENAI_API_KEY before running TblApi");
        }
        // Construct a JSON payload using a text block (Java 15+)
        String jsonBody = """
            {
                "messages": [
                    {
                        "role": "user",
                        "content": "%s"
                    }
                ],
                "temperature": 0.0,
                "max_tokens": 300
            }
            """.formatted(userPrompt); // %s is replaced with userPrompt

        // Build the HTTP POST request
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ENDPOINT))
            .header("Content-Type", "application/json")  // Send as JSON
            .header("api-key", API_KEY)                  // Authentication (provided later)
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        // Send the request using Java's HttpClient and capture the response
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body(); // return the response JSON as a string
    }

    /**
     * Extracts the assistant's message content from the JSON response.
     * 
     * @param responseBody the full response string returned by the API
     * @return the "content" field of the first message in the choices array
     */
    public static String extractContentFromResponse(String responseBody) {
        JSONObject json = new JSONObject(responseBody);
        JSONArray choices = json.getJSONArray("choices");
        JSONObject firstChoice = choices.getJSONObject(0);
        JSONObject message = firstChoice.getJSONObject("message");

        return message.getString("content").trim(); // Return the actual BaZi content
    }
}
