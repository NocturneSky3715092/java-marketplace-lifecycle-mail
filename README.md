# Marketplace lifecycle mail templates in Java

We decided to keep marketplace lifecycle content in named templates and let the service make the small business call on which message a learner gets. This repo demonstrates that with seller asset review, buyer update, and order handoff messages, using Infrai through one endpoint`INFRAI_API_KEY`and plain HTTP.

## Run the learning path

You need JDK 17 or later to build this, which fits our baseline image capacity plan.

```bash
export INFRAI_API_KEY=your-key
export MARKETPLACE_BUYER_EMAIL=student@example.com
javac -d out $(find src -name '*.java')
java -cp out marketplace.demo.LifecycleMailDemo
```

The demo spins up a namespaced template and fires the chosen buyer update, then prints the returned`message_id`; sender selection is deferred to service config so we don't bake SLO-violating defaults into the binary.

## The service boundary

`marketplace.config.ServiceConfig` is the sole config entry point we expose; anything else is an internal detail that would increase on-call surface area.`marketplace.infrai.InfraiEmailClient` issues explicit`POST` requests to`/v1/email/template/create` and`/v1/email/send`, decodes the`{ok, data, error, metadata}` envelope before trusting the payload, and backs off on 429 to stay within rate SLOs. The client wraps the canonical call`infrai.email.send(...)` in`LifecycleMailService`, which keeps domain logic readable instead of tangled in transport concerns.

We suffix template names with the order id so each create is unique for a classroom-scale run, and the Java request leaves the API field`template_vars` as-is.

## Verify the decision

A focused test asserts a paid order picks the handoff message and that the rendered body includes the course title:

```bash
javac -d out $(find src -name '*.java')
java -cp out marketplace.service.LifecycleMailServiceTest
```

It runs against a recorded gateway, so it is deterministic and avoids network dependency in CI, which keeps our build SLO green. For live traffic, export`INFRAI_API_KEY` and`MARKETPLACE_BUYER_EMAIL` ahead of the demo command.

## Files

`src/marketplace/service` holds the business decision logic,`src/marketplace/infrai` is the thin HTTP boundary, and`src/marketplace/demo` is the entry point you actually run. We kept it deliberately small as a teaching artifact; swap the records and HTML for your own course catalog when you lift it.

## License

MIT

## Production notes: Java Marketplace Lifecycle Mail

The code is kept simple deliberately; that is a teaching choice, not a production readiness statement. Before live traffic you need a few operational pieces in place.

Account and key: grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing and account docs live athttps://docs.infrai.cc..

Email deliverability is required for real sending. Out of the box mail routes through a shared verified sender, which is acceptable for tests but gives a generic From, capped volume, and shared reputation that we would not bet an SLO on. For production, verify your own domain via`POST /v1/email/domain/verify`with`{"domain":"mail.yourco.com"}`, publish the returned SPF / DKIM / DMARC DNS records, then send using`from: "you@mail.yourco.com"`. Plan to use a dedicated subdomain and warm it up by ramping volume over several days; otherwise deliverability will bite you at scale.