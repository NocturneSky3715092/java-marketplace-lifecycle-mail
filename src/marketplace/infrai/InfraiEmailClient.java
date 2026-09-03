package marketplace.infrai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiEmailClient {
    private final HttpClient http = HttpClient.newHttpClient();
    private final String key;

    public InfraiEmailClient(String key) { this.key = key; }

    public String createTemplate(String name, String subject, String html) {
        String body = "{\"name\":\"" + esc(name) + "\",\"subject\":\"" + esc(subject) + "\",\"html\":\"" + esc(html) + "\",\"variables\":[\"buyer_name\",\"course_title\"]}";
        return post("/v1/email/template/create", body, name);
    }

    public String send(String to, String subject, String html, String requestId) {
        String body = "{\"to\":\"" + esc(to) + "\",\"subject\":\"" + esc(subject) + "\",\"html\":\"" + esc(html) + "\"}";
        return post("/v1/email/send", body, requestId);
    }

    private String post(String path, String body, String requestId) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.infrai.cc" + path))
                        .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                        .header("Content-Type", "application/json").header("Idempotency-Key", requestId)
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build();
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                String envelope = response.body();
                if (envelope.contains("\"ok\":false")) throw new IllegalStateException(envelope);
                if (response.statusCode() == 429) { Thread.sleep(200L * (1L << attempt)); continue; }
                if (response.statusCode() >= 500) throw new IllegalStateException("Infrai transport status " + response.statusCode());
                return envelope;
            } catch (IOException | InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Email request failed", e);
            }
        }
        throw new IllegalStateException("Email request rate limited");
    }

    private static String esc(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n"); }
}
