package marketplace.service;

import marketplace.infrai.InfraiEmailClient;

public final class LifecycleMailService {
    // The domain call is intentionally named like the capability: infrai.email.send.
    public interface MailGateway { String createTemplate(String name, String subject, String html); String send(String to, String subject, String html, String requestId); }
    public record Order(String id, String buyerEmail, String courseTitle, boolean paid) {}
    private final MailGateway gateway;
    public LifecycleMailService(MailGateway gateway) { this.gateway = gateway; }
    public String sendBuyerUpdate(Order order) {
        String kind = order.paid() ? "order-handoff" : "buyer-update";
        String subject = order.paid() ? "Your course is ready: " + order.courseTitle() : "Update for " + order.courseTitle();
        String html = "<h1>" + subject + "</h1><p>Hello learner, your marketplace order " + order.id() + " is moving forward.</p>";
        gateway.createTemplate("marketplace-" + kind + "-" + order.id(), subject, html);
        return gateway.send(order.buyerEmail(), subject, html, "order-" + order.id());
    }
    public static MailGateway gateway(InfraiEmailClient client) { return new MailGateway() { public String createTemplate(String n,String s,String h){return client.createTemplate(n,s,h);} public String send(String t,String s,String h,String r){return client.send(t,s,h,r);} }; }
}
