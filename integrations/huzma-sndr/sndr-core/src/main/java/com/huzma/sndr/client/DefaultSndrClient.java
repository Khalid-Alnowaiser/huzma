package com.huzma.sndr.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huzma.sndr.exception.SndrAuthenticationException;
import com.huzma.sndr.exception.SndrException;
import com.huzma.sndr.exception.SndrRateLimitException;
import com.huzma.sndr.exception.SndrServerException;
import com.huzma.sndr.exception.SndrValidationException;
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
import com.huzma.sndr.model.SndrError;
import com.huzma.sndr.model.Template;
import com.huzma.sndr.model.Webhook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Objects;

/**
 * Default {@link SndrClient} backed by Spring {@link WebClient}, used synchronously.
 *
 * <p>Construct via {@link SndrClient#builder()} rather than directly.
 */
final class DefaultSndrClient implements SndrClient {

    private static final String IDEMPOTENCY_KEY_HEADER = "Idempotency-Key";

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final Duration timeout;

    DefaultSndrClient(WebClient webClient, ObjectMapper objectMapper, Duration timeout) {
        this.webClient = Objects.requireNonNull(webClient, "webClient");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
        this.timeout = Objects.requireNonNull(timeout, "timeout");
    }

    @Override
    public SendEmailResponse sendEmail(SendEmailRequest request) {
        return sendEmail(request, null);
    }

    @Override
    public SendEmailResponse sendEmail(SendEmailRequest request, String idempotencyKey) {
        Objects.requireNonNull(request, "request");
        return post("/v1/send", request, idempotencyKey, SendEmailResponse.class);
    }

    @Override
    public EmailPage listEmails(EmailListRequest request) {
        EmailListRequest query = request != null ? request : EmailListRequest.first();
        String body = blockForBody(webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/v1/emails");
                    if (query.limit() != null) {
                        uriBuilder.queryParam("limit", query.limit());
                    }
                    if (query.cursor() != null) {
                        uriBuilder.queryParam("cursor", query.cursor());
                    }
                    return uriBuilder.build();
                })
                .retrieve()
                .bodyToMono(String.class));
        return readJson(body, EmailPage.class);
    }

    @Override
    public Email getEmail(String id) {
        Objects.requireNonNull(id, "id");
        String body = blockForBody(webClient.get()
                .uri("/v1/emails/{id}", id)
                .retrieve()
                .bodyToMono(String.class));
        return readJson(body, Email.class);
    }

    @Override
    public Domain createDomain(CreateDomainRequest request) {
        Objects.requireNonNull(request, "request");
        return post("/v1/domains", request, null, Domain.class);
    }

    @Override
    public Template createTemplate(CreateTemplateRequest request) {
        Objects.requireNonNull(request, "request");
        return post("/v1/templates", request, null, Template.class);
    }

    @Override
    public ApiKey createApiKey(CreateApiKeyRequest request) {
        Objects.requireNonNull(request, "request");
        return post("/v1/api-keys", request, null, ApiKey.class);
    }

    @Override
    public Webhook createWebhook(CreateWebhookRequest request) {
        Objects.requireNonNull(request, "request");
        return post("/v1/webhooks", request, null, Webhook.class);
    }

    private <T> T post(String path, Object requestBody, String idempotencyKey, Class<T> type) {
        String payload = writeJson(requestBody);
        String body = blockForBody(webClient.post()
                .uri(path)
                .headers(headers -> {
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    if (idempotencyKey != null) {
                        headers.set(IDEMPOTENCY_KEY_HEADER, idempotencyKey);
                    }
                })
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class));
        return readJson(body, type);
    }

    private String blockForBody(Mono<String> mono) {
        try {
            return mono.block(timeout);
        } catch (WebClientResponseException e) {
            throw mapResponseError(e);
        } catch (WebClientRequestException e) {
            throw new SndrException("SNDR request failed: " + e.getMostSpecificCause().getMessage(), e);
        } catch (IllegalStateException e) {
            throw new SndrException("SNDR request timed out after " + timeout, e);
        }
    }

    private SndrException mapResponseError(WebClientResponseException e) {
        int status = e.getStatusCode().value();
        SndrError error = parseError(e.getResponseBodyAsString());
        String code = error != null ? error.code() : null;
        String requestId = error != null ? error.requestId() : null;
        String message = error != null && error.message() != null
                ? error.message()
                : "SNDR request failed with status " + status;
        return switch (status) {
            case 401 -> new SndrAuthenticationException(status, code, requestId, message);
            case 429 -> new SndrRateLimitException(status, code, requestId, message, parseRetryAfter(e));
            case 400, 422 -> new SndrValidationException(status, code, requestId, message);
            default -> status >= 500
                    ? new SndrServerException(status, code, requestId, message)
                    : new SndrException(status, code, requestId, message);
        };
    }

    private SndrError parseError(String rawBody) {
        if (rawBody == null || rawBody.isBlank()) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(rawBody);
            JsonNode errorNode = root.get("error");
            if (errorNode == null || errorNode.isNull()) {
                return null;
            }
            return objectMapper.treeToValue(errorNode, SndrError.class);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

    private Long parseRetryAfter(WebClientResponseException e) {
        String value = e.getHeaders().getFirst(HttpHeaders.RETRY_AFTER);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new SndrException("Failed to serialize SNDR request", e);
        }
    }

    private <T> T readJson(String body, Class<T> type) {
        if (body == null || body.isBlank()) {
            throw new SndrException("SNDR returned an empty response body");
        }
        try {
            return objectMapper.readValue(body, type);
        } catch (JsonProcessingException e) {
            throw new SndrException("Failed to parse SNDR response", e);
        }
    }
}
