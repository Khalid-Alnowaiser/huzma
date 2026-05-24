# SNDR API Reference

> Source of truth for the `huzma-sndr` integration. This document mirrors the
> public SNDR HTTP API; the Java client in `sndr-core` is a typed wrapper over it.

Base URL: `https://api.sndr.sh`

## Authentication

All requests require a Bearer token. Tokens are scoped to an environment (`live` or
`test`) and an organisation.

```bash
Authorization: Bearer sndr_live_x9k2...
```

Never commit keys. Supply them via the `SNDR_API_KEY` environment variable.

## Endpoints

| Method & path | Description |
| --- | --- |
| `POST /v1/send` | Send an email. Idempotent if the `Idempotency-Key` header is supplied. |
| `GET /v1/emails` | List sent emails. Paginated. |
| `GET /v1/emails/:id` | Retrieve a single email by ID. |
| `POST /v1/domains` | Add a sending domain. Returns DNS records. |
| `POST /v1/templates` | Create a template. Templates are versioned. |
| `POST /v1/api-keys` | Create an API key. The full key is returned once. |
| `POST /v1/webhooks` | Register a webhook endpoint. Returns the signing secret. |

### POST /v1/send

```json
{
  "from": "hello@yourdomain.com",
  "to": ["customer@example.com"],
  "subject": "Welcome aboard",
  "html": "<p>Thanks for joining us.</p>"
}
```

Optional fields: `cc`, `bcc`, `reply_to`, `text`. Supply an `Idempotency-Key` header to
make retries safe — sending the same key twice returns the original result instead of
sending again. Returns `{ "id": "..." }`.

### GET /v1/emails

Paginated list of sent emails. Response shape:

```json
{
  "data": [ { "id": "...", "from": "...", "to": ["..."], "subject": "...", "status": "delivered", "created_at": "2026-05-24T09:00:00Z" } ],
  "has_more": true,
  "next_cursor": "em_8a91lk2"
}
```

Query params: `limit` (page size), `cursor` (opaque cursor from `next_cursor`).

### GET /v1/emails/:id

Returns a single `email` object.

### POST /v1/domains

```json
{ "name": "yourdomain.com" }
```

Returns the domain plus the DNS records you must add to verify it:

```json
{
  "id": "dom_...",
  "name": "yourdomain.com",
  "status": "pending",
  "dns_records": [ { "type": "TXT", "name": "...", "value": "...", "status": "pending" } ]
}
```

### POST /v1/templates

Templates are versioned. Each create returns a new `version`.

```json
{ "name": "welcome", "subject": "Welcome", "html": "<h1>Hi {{name}}</h1>", "text": "Hi {{name}}" }
```

### POST /v1/api-keys

The full key is returned **once** in the `key` field — store it immediately.

```json
{ "name": "ci-pipeline", "environment": "test" }
```

### POST /v1/webhooks

Register an endpoint to receive events.

```json
{ "url": "https://yourapp.com/webhooks/sndr", "events": ["email.delivered", "email.bounced"] }
```

The response returns the webhook plus a **`secret_prefix`** (a short, non-sensitive
identifier) — **not** the full signing secret:

```json
{
  "id": "wh_...",
  "organization_id": "org_...",
  "url": "https://yourapp.com/webhooks/sndr",
  "events": ["email.delivered", "email.bounced"],
  "secret_prefix": "whsec__W1WZd",
  "active": true,
  "created_at": "2026-05-24T09:49:02Z"
}
```

The full `whsec_...` signing secret is shown **once in the SNDR dashboard** when the
endpoint is created. Copy it then and configure it in your app to verify deliveries.

## Errors

SNDR uses standard HTTP status codes plus a structured error envelope:

```json
{
  "error": {
    "code": "invalid_recipient",
    "message": "Recipient \"not-an-email\" is not a valid address",
    "request_id": "req_8a91lk2"
  }
}
```

### Common codes

| Code | Meaning |
| --- | --- |
| `invalid_request` | Your payload was malformed. |
| `unauthenticated` | Missing or invalid API key. |
| `rate_limited` | Slow down or contact support. |
| `domain_not_verified` | Verify your sending domain first. |
| `recipient_suppressed` | Recipient is on your suppression list. |

### How the Java client maps errors

| HTTP status | Exception |
| --- | --- |
| 401 | `SndrAuthenticationException` |
| 429 | `SndrRateLimitException` |
| 400, 422 | `SndrValidationException` |
| 5xx | `SndrServerException` |
| other non-2xx | `SndrException` (base) |

Every exception carries the HTTP status, the provider `code`, the `request_id`, and the
message. Raw HTTP exceptions are never surfaced.

## Webhooks

SNDR delivers signed, retried, and replayable webhook events for every change to a
message.

### Events

- `email.queued`
- `email.delivered`
- `email.bounced`
- `email.failed`
- `email.complained`

### Verifying signatures

Every payload is signed with HMAC-SHA256 using the endpoint's signing secret. The
signature is sent in the `X-Sndr-Signature` header.

Reference implementation (JavaScript):

```js
import { createHmac } from 'crypto';

function verify(req, secret) {
  const sig = req.headers['x-sndr-signature'];
  const expected = createHmac('sha256', secret).update(req.rawBody).digest('hex');
  return sig === expected;
}
```

The Java equivalent is provided by `com.huzma.sndr.webhook.SndrWebhooks`:

```java
boolean ok = SndrWebhooks.isValid(rawBody, signatureHeader, signingSecret);
WebhookEvent event = SndrWebhooks.parseEvent(rawBody, signatureHeader, signingSecret);
```

## Using the raw API (no SDK)

SNDR is a plain HTTPS + JSON API. If you'd rather skip the dependency, `fetch` works:

```js
const res = await fetch('https://api.sndr.sh/v1/send', {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${process.env.SNDR_API_KEY}`,
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    from: 'hello@yourdomain.com',
    to: ['customer@example.com'],
    subject: 'Welcome aboard',
    html: '<p>Thanks for joining us.</p>',
  }),
});

if (!res.ok) {
  const { error } = await res.json();
  throw new Error(`${error.code}: ${error.message}`);
}

const { id } = await res.json();
```

> Note on field formats: the API uses `snake_case` JSON. Timestamps are assumed to be
> ISO-8601 strings and are deserialized to `java.time.Instant`. Pagination uses
> `data` / `has_more` / `next_cursor`. Adjust the DTOs if the live API differs.
