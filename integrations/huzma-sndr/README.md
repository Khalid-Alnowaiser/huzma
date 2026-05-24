# Huzma — SNDR

A Spring Boot starter for the **SNDR** transactional email API. This is the first Huzma integration and sets the conventions for the ecosystem.

Full endpoint reference: [`../../docs/sndr-api.md`](../../docs/sndr-api.md).

## Modules

| Module | Description |
| --- | --- |
| `sndr-core` | `SndrClient`, typed DTOs, exception hierarchy, webhook verifier. No Spring Boot dependency. |
| `sndr-spring-boot-autoconfigure` | `SndrProperties`, auto-config, conditional client bean. |
| `sndr-spring-boot-starter` | Convenience starter — add this one dependency. |
| `sndr-example` | Minimal runnable Spring Boot demo. |

## Installation

```xml
<dependency>
    <groupId>io.github.khalidalnowaiser.huzma</groupId>
    <artifactId>sndr-spring-boot-starter</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

## Configuration

```yaml
huzma:
  sndr:
    enabled: true
    api-key: ${SNDR_API_KEY}
    base-url: https://api.sndr.sh
    timeout: 10s
    connect-timeout: 5s
```

When `api-key` is set, a `SndrClient` bean is auto-configured. Inject it anywhere.

## Usage

```java
@Service
class WelcomeMailer {

    private final SndrClient sndr;

    WelcomeMailer(SndrClient sndr) {
        this.sndr = sndr;
    }

    void welcome(String email) {
        SendEmailResponse response = sndr.sendEmail(SendEmailRequest.builder()
                .from("hello@yourdomain.com")
                .to(email)
                .subject("Welcome")
                .html("<h1>Hello</h1>")
                .build());
        // Optional idempotency:
        // sndr.sendEmail(request, "order-1234");
    }
}
```

### Supported calls

| Method | Endpoint |
| --- | --- |
| `sendEmail(request[, idempotencyKey])` | `POST /v1/send` |
| `listEmails(EmailListRequest)` | `GET /v1/emails` |
| `getEmail(id)` | `GET /v1/emails/:id` |
| `createDomain(CreateDomainRequest)` | `POST /v1/domains` |
| `createTemplate(CreateTemplateRequest)` | `POST /v1/templates` |
| `createApiKey(CreateApiKeyRequest)` | `POST /v1/api-keys` |
| `createWebhook(CreateWebhookRequest)` | `POST /v1/webhooks` |

### Use without Spring

The client is framework-agnostic:

```java
SndrClient sndr = SndrClient.builder()
        .apiKey(System.getenv("SNDR_API_KEY"))
        .build();
```

## Error handling

Provider errors map to a typed hierarchy; raw HTTP exceptions are never surfaced.

| HTTP | Exception |
| --- | --- |
| 401 | `SndrAuthenticationException` |
| 429 | `SndrRateLimitException` (with `retryAfterSeconds()`) |
| 400 / 422 | `SndrValidationException` |
| 5xx | `SndrServerException` |
| other | `SndrException` |

Each carries `statusCode()`, `code()`, and `requestId()`.

## Verifying webhooks

`POST /v1/webhooks` returns only a `secretPrefix`, **not** the full signing secret — the
full `whsec_...` value is shown once in the SNDR dashboard. Store it and verify deliveries
with it:

```java
@PostMapping("/webhooks/sndr")
ResponseEntity<String> receive(@RequestBody String body,
                               @RequestHeader("X-Sndr-Signature") String signature) {
    WebhookEvent event = SndrWebhooks.parseEvent(body, signature, signingSecret); // throws on bad signature
    return ResponseEntity.ok("ok");
}
```

## Running the example

The example injects `SndrClient` and exposes one small endpoint per call
([`SndrDemoController`](sndr-example/src/main/java/com/huzma/sndr/example/SndrDemoController.java)).

Put your key in `application-local.yml` (copy from `application-local.yml.example`) or set
`SNDR_API_KEY`, then:

```bash
../../mvnw -pl :sndr-example spring-boot:run

curl -X POST "localhost:8080/send?from=hello@yourdomain.com&to=you@example.com"
curl       "localhost:8080/emails?limit=10"
curl       "localhost:8080/emails/em_123"
curl -X POST "localhost:8080/domains?name=yourdomain.com"
curl -X POST "localhost:8080/templates?name=welcome"
curl -X POST "localhost:8080/api-keys?name=ci"
curl -X POST "localhost:8080/webhooks?url=https://yourapp.com/webhooks/sndr"
```

**Webhooks, end to end:** `POST /webhooks` registers an endpoint (point its `url` at a
publicly reachable address — SNDR can't reach `localhost`; use a tunnel like cloudflared or
ngrok). The create response gives only a `secretPrefix`; copy the full `whsec_...` secret
from the SNDR dashboard into `demo.sndr.webhook-secret` (in `application-local.yml`). The
demo then verifies inbound deliveries at `POST /webhooks/sndr` (a bad signature returns `401`).

(`from` must be on a verified domain.) See also [`../../docs/sndr-api.md`](../../docs/sndr-api.md).

## Testing

```bash
../../mvnw -pl :sndr-core,:sndr-spring-boot-autoconfigure test
```

Covers success, auth, validation, rate-limit, server, and timeout paths against a mock
HTTP server, plus webhook signature verification and auto-configuration.

## Provider links

- SNDR API: https://api.sndr.sh
