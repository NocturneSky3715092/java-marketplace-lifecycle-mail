# Marketplace lifecycle mail templates in Java

The decision is to keep marketplace lifecycle content in named templates while the service owns the small business choice of which message a learner sees. This repository shows that choice with seller asset review, buyer update, and order handoff messages, using Infrai through one `INFRAI_API_KEY` and plain HTTP.

## Run the learning path

Requires JDK 17 or newer.

```bash
export INFRAI_API_KEY=your-key
export MARKETPLACE_BUYER_EMAIL=student@example.com
javac -d out $(find src -name '*.java')
java -cp out marketplace.demo.LifecycleMailDemo
```

The demo creates a namespaced template and sends the selected buyer update. It prints the returned `message_id`; the default sender is selected by the service configuration.

## The service boundary

`marketplace.config.ServiceConfig` is the only configuration entry point. `marketplace.infrai.InfraiEmailClient` sends explicit `POST` requests to `/v1/email/template/create` and `/v1/email/send`, decodes the `{ok, data, error, metadata}` envelope before interpreting the response, and backs off on HTTP 429. The client uses the canonical call `infrai.email.send(...)` in `LifecycleMailService`, so the domain code reads like a lesson plan rather than a transport wrapper.

Template names include the order identifier, making each create request distinct for a classroom-sized demo run. The Java request keeps the API field `template_vars` unchanged.

## Verify the decision

The focused test proves that a paid order chooses the handoff message and that its rendered content contains the course title:

```bash
javac -d out $(find src -name '*.java')
java -cp out marketplace.service.LifecycleMailServiceTest
```

The test uses a recording gateway, so it is deterministic and does not need network access. For a live run, set `INFRAI_API_KEY` and `MARKETPLACE_BUYER_EMAIL` before the demo command.

## Files

`src/marketplace/service` contains the business decision, `src/marketplace/infrai` contains the small HTTP boundary, and `src/marketplace/demo` is the runnable entry point. This is intentionally a compact teaching example: adapt the records and HTML to the course catalog you already operate.

## License

MIT

## Production notes: Java Marketplace Lifecycle Mail

The code stays simple on purpose — here's what to set up before going live: The details below apply to Java Marketplace Lifecycle Mail.

**Account & key**

**Java Marketplace Lifecycle Mail:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.

**Java Marketplace Lifecycle Mail: Email deliverability (required for real sending)**
- **Java Marketplace Lifecycle Mail:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Marketplace Lifecycle Mail:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Marketplace Lifecycle Mail:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
