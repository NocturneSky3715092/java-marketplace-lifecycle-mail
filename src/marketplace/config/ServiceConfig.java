package marketplace.config;

public record ServiceConfig(String apiKey, String buyerEmail) {
    public static ServiceConfig fromEnvironment() {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String email = System.getenv().getOrDefault("MARKETPLACE_BUYER_EMAIL", "learner@example.com");
        return new ServiceConfig(key, email);
    }
}
