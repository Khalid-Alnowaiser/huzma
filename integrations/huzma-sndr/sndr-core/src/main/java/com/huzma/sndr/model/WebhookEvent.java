package com.huzma.sndr.model;

import java.time.Instant;
import java.util.Map;

/**
 * A webhook event delivered by SNDR. The {@code data} payload varies by {@link #type()},
 * so it is exposed as a map rather than a fixed shape.
 */
public record WebhookEvent(
        String id,
        WebhookEventType type,
        Instant createdAt,
        Map<String, Object> data) {
}
