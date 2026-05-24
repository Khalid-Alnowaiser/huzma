package com.huzma.sndr.client;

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

/**
 * Typed client for the SNDR API.
 *
 * <p>Obtain an instance with the builder (works with or without Spring):
 *
 * <pre>{@code
 * SndrClient client = SndrClient.builder().apiKey(System.getenv("SNDR_API_KEY")).build();
 * SendEmailResponse response = client.sendEmail(SendEmailRequest.builder()
 *     .from("hello@example.com").to("user@example.com").subject("Hi").html("<p>Hi</p>").build());
 * }</pre>
 *
 * <p>All methods throw {@link com.huzma.sndr.exception.SndrException} (or a subtype)
 * on failure; raw HTTP exceptions are never surfaced.
 */
public interface SndrClient {

    /** {@code POST /v1/send}. */
    SendEmailResponse sendEmail(SendEmailRequest request);

    /**
     * {@code POST /v1/send} with an {@code Idempotency-Key} header — sending the same key
     * twice returns the original result instead of sending again.
     */
    SendEmailResponse sendEmail(SendEmailRequest request, String idempotencyKey);

    /** {@code GET /v1/emails}. */
    EmailPage listEmails(EmailListRequest request);

    /** {@code GET /v1/emails/:id}. */
    Email getEmail(String id);

    /** {@code POST /v1/domains}. */
    Domain createDomain(CreateDomainRequest request);

    /** {@code POST /v1/templates}. */
    Template createTemplate(CreateTemplateRequest request);

    /** {@code POST /v1/api-keys}. */
    ApiKey createApiKey(CreateApiKeyRequest request);

    /** {@code POST /v1/webhooks}. */
    Webhook createWebhook(CreateWebhookRequest request);

    /** Start building a client. Set at least an {@code apiKey} before calling build. */
    static SndrClientBuilder builder() {
        return new SndrClientBuilder();
    }
}
