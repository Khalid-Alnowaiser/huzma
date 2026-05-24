package com.huzma.sndr.model;

import java.time.Instant;
import java.util.List;

/**
 * A registered webhook endpoint returned by {@code POST /v1/webhooks}.
 *
 * <p>Note: the API returns only a {@code secretPrefix} (a short, non-sensitive identifier),
 * not the full signing secret. The full {@code whsec_...} secret is shown once in the SNDR
 * dashboard when the endpoint is created — store it there and configure it in your app to
 * verify deliveries (see {@link com.huzma.sndr.webhook.SndrWebhooks}).
 */
public record Webhook(
        String id,
        String organizationId,
        String url,
        List<String> events,
        String secretPrefix,
        boolean active,
        Instant createdAt) {
}
