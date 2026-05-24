package com.huzma.sndr.example;

import com.huzma.sndr.client.SndrClient;
import com.huzma.sndr.exception.SndrException;
import com.huzma.sndr.exception.SndrWebhookSignatureException;
import com.huzma.sndr.model.ApiKey;
import com.huzma.sndr.model.CreateApiKeyRequest;
import com.huzma.sndr.model.CreateDomainRequest;
import com.huzma.sndr.model.CreateTemplateRequest;
import com.huzma.sndr.model.CreateWebhookRequest;
import com.huzma.sndr.model.Domain;
import com.huzma.sndr.model.Email;
import com.huzma.sndr.model.EmailListRequest;
import com.huzma.sndr.model.EmailPage;
import com.huzma.sndr.model.SendEmailRequest;
import com.huzma.sndr.model.SendEmailResponse;
import com.huzma.sndr.model.Template;
import com.huzma.sndr.model.Webhook;
import com.huzma.sndr.model.WebhookEvent;
import com.huzma.sndr.webhook.SndrWebhooks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Demonstrates every {@link SndrClient} call plus receiving signed webhooks. Inject the
 * client, then use it — that's it. Each endpoint takes simple query params.
 *
 * <pre>{@code
 * curl -X POST "localhost:8080/send?from=hello@yourdomain.com&to=you@example.com"
 * curl       "localhost:8080/emails?limit=10"
 * curl       "localhost:8080/emails/em_123"
 * curl -X POST "localhost:8080/domains?name=yourdomain.com"
 * curl -X POST "localhost:8080/templates?name=welcome"
 * curl -X POST "localhost:8080/api-keys?name=ci"
 * curl -X POST "localhost:8080/webhooks?url=https://yourapp.com/webhooks/sndr"
 * }</pre>
 */
@RestController
public class SndrDemoController {

    private final SndrClient sndr;

    /** Full webhook signing secret, copied from the SNDR dashboard. Blank disables verification. */
    private final String webhookSecret;

    public SndrDemoController(SndrClient sndr,
                             @Value("${demo.sndr.webhook-secret:}") String webhookSecret) {
        this.sndr = sndr;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/send")
    public SendEmailResponse send(@RequestParam String from, @RequestParam String to) {
        return sndr.sendEmail(SendEmailRequest.builder()
                .from(from)
                .to(to)
                .subject("Hello from Huzma")
                .html("<h1>It works!</h1><p>Sent with the SNDR starter.</p>")
                .build());
    }

    @GetMapping("/emails")
    public EmailPage listEmails(@RequestParam(required = false) Integer limit,
                                @RequestParam(required = false) String cursor) {
        return sndr.listEmails(EmailListRequest.builder().limit(limit).cursor(cursor).build());
    }

    @GetMapping("/emails/{id}")
    public Email getEmail(@PathVariable String id) {
        return sndr.getEmail(id);
    }

    @PostMapping("/domains")
    public Domain createDomain(@RequestParam String name) {
        return sndr.createDomain(CreateDomainRequest.of(name));
    }

    @PostMapping("/templates")
    public Template createTemplate(@RequestParam String name) {
        return sndr.createTemplate(CreateTemplateRequest.builder()
                .name(name)
                .subject("Welcome")
                .html("<h1>Hi {{name}}</h1>")
                .build());
    }

    @PostMapping("/api-keys")
    public ApiKey createApiKey(@RequestParam String name) {
        return sndr.createApiKey(CreateApiKeyRequest.of(name, "test"));
    }

    /** Register a webhook. The full signing secret is shown once in the SNDR dashboard, not here. */
    @PostMapping("/webhooks")
    public Webhook createWebhook(@RequestParam String url) {
        return sndr.createWebhook(CreateWebhookRequest.builder()
                .url(url)
                .events("email.delivered", "email.bounced")
                .build());
    }

    /** Receive a webhook delivery and verify it with the configured signing secret. */
    @PostMapping("/webhooks/sndr")
    public WebhookEvent receiveWebhook(@RequestBody String payload,
                                       @RequestHeader("X-Sndr-Signature") String signature) {
        if (webhookSecret == null || webhookSecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Set demo.sndr.webhook-secret (copy it from the SNDR dashboard) to verify deliveries.");
        }
        return SndrWebhooks.parseEvent(payload, signature, webhookSecret);
    }

    @ExceptionHandler(SndrWebhookSignatureException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String invalidSignature() {
        return "Invalid webhook signature";
    }

    /** Surface SNDR errors with their real status, code, and message instead of a blank 500. */
    @ExceptionHandler(SndrException.class)
    public ResponseEntity<Map<String, Object>> handleSndrError(SndrException e) {
        int status = e.statusCode() > 0 ? e.statusCode() : 502;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("code", e.code());
        body.put("message", e.getMessage());
        body.put("requestId", e.requestId());
        return ResponseEntity.status(status).body(body);
    }
}
