package com.placement;

import java.net.URI;
import java.net.http.*;
import java.util.regex.*;

/** Gen AI feature: asks Claude for interview questions. Set ANTHROPIC_API_KEY to enable. */
public final class AiService {
    private AiService() {}

    public static String interviewQuestions(String company, String skill) throws Exception {
        String key = System.getenv("ANTHROPIC_API_KEY");
        if (key == null || key.isBlank()) {
            return "Set the ANTHROPIC_API_KEY environment variable to enable AI-generated questions.";
        }
        String prompt = "Give 5 concise interview questions for a fresher applying to " + company
            + " with focus on " + skill + ". Plain text, numbered.";
        String body = "{\"model\":\"claude-sonnet-5-5\",\"max_tokens\":600,\"messages\":"
            + "[{\"role\":\"user\",\"content\":" + Json.write(prompt) + "}]}";
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.anthropic.com/v1/messages"))
            .header("content-type", "application/json")
            .header("x-api-key", key)
            .header("anthropic-version", "2023-06-01")
            .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        String res = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString()).body();
        Matcher m = Pattern.compile("\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(res);
        if (!m.find()) return "AI service error: " + res;
        return m.group(1).replace("\\n", "\n").replace("\\\"", "\"");
    }
}
