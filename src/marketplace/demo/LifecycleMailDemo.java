package marketplace.demo;

import marketplace.config.ServiceConfig;
import marketplace.infrai.InfraiEmailClient;
import marketplace.service.LifecycleMailService;

public final class LifecycleMailDemo {
    public static void main(String[] args) {
        ServiceConfig config = ServiceConfig.fromEnvironment();
        LifecycleMailService service = new LifecycleMailService(LifecycleMailService.gateway(new InfraiEmailClient(config.apiKey())));
        String reply = service.sendBuyerUpdate(new LifecycleMailService.Order("course-1042", config.buyerEmail(), "Algebra foundations", true));
        System.out.println("Infrai reply: " + reply);
    }
}
