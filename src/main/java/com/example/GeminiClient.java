package com.example;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Minimal Gemini client that sends a user prompt to the Generative Language API and prints the reply.
 *
 * Notes:
 * - Set environment variable GOOGLE_API_KEY to an API key with access to the Generative Language API.
 * - If your project uses OAuth/service accounts, replace the key query parameter with an Authorization header.
 */
public class GeminiClient {
    private static final String ENV_API_KEY = "GOOGLE_API_KEY";
    // Model name - adjust to a model available in your Google Cloud project
    private static final String MODEL = "gemini-1.0";
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        String apiKey = System.getenv(ENV_API_KEY);
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("Please set the environment variable " + ENV_API_KEY + " to your API key.");
            System.exit(1);
        }

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.print("Ask a question: ");
        String userQuery = scanner.nextLine().trim();
        if (userQuery.isEmpty()) {
            System.err.println("Empty question. Exiting.");
            System.exit(1);
        }

        try {
            String response = sendPrompt(apiKey, userQuery);
            System.out.println("\nGemini reply:\n" + response);
        } catch (IOException | InterruptedException e) {
            System.err.println("Request failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static String sendPrompt(String apiKey, String promptText) throws IOException, InterruptedException {
        String url = String.format("https://generativelanguage.googleapis.com/v1beta2/models/%s:generateText?key=%s",
                MODEL, apiKey);

        JsonObject prompt = new JsonObject();
        prompt.addProperty("text", promptText);

        JsonObject body = new JsonObject();
        body.add("prompt", prompt);
        // optional: control randomness
        body.addProperty("temperature", 0.2);

        String requestJson = gson.toJson(body);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int status = response.statusCode();
        if (status / 100 != 2) {
            throw new IOException("API returned status " + status + ": " + response.body());
        }

        JsonObject json = gson.fromJson(response.body(), JsonObject.class);
        String answer = extractAnswer(json);
        if (answer == null) throw new IOException("No answer found in response: " + response.body());
        return answer;
    }

    private static String extractAnswer(JsonObject json) {
        if (json == null) return null;
        if (json.has("candidates")) {
            JsonArray candidates = json.getAsJsonArray("candidates");
            if (candidates.size() > 0) {
                JsonObject first = candidates.get(0).getAsJsonObject();
                if (first.has("output")) return first.get("output").getAsString();
                if (first.has("content")) return first.get("content").getAsString();
            }
        }
        if (json.has("output")) return json.get("output").getAsString();
        if (json.has("responses")) {
            JsonArray responses = json.getAsJsonArray("responses");
            if (responses.size() > 0) {
                JsonObject r = responses.get(0).getAsJsonObject();
                if (r.has("content")) return r.get("content").getAsString();
            }
        }
        return null;
    }
}
