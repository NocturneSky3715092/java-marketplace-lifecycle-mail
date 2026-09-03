package marketplace.service;

public final class LifecycleMailServiceTest {
    public static void main(String[] args) {
        final String[] sent = new String[2];
        LifecycleMailService.MailGateway gateway = new LifecycleMailService.MailGateway() {
            public String createTemplate(String name, String subject, String html) { sent[0] = name; return "created"; }
            public String send(String to, String subject, String html, String requestId) { sent[1] = subject; return "{\"message_id\":\"m-1\"}"; }
        };
        new LifecycleMailService(gateway).sendBuyerUpdate(new LifecycleMailService.Order("o-7", "learner@example.com", "Geometry", true));
        if (!sent[0].startsWith("marketplace-order-handoff-o-7")) throw new AssertionError(sent[0]);
        if (!sent[1].contains("Your course is ready: Geometry")) throw new AssertionError(sent[1]);
        System.out.println("lifecycle decision test passed");
    }
}
