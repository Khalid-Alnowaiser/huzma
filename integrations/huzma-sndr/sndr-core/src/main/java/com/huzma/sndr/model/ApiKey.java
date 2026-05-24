package com.huzma.sndr.model;

import java.time.Instant;

/**
 * An API key returned by {@code POST /v1/api-keys}.
 *
 * <p>The full {@code key} value is only present on the create response — store it
 * immediately, it cannot be retrieved again.
 */
public record ApiKey(
        String id,
        String name,
        String key,
        String environment,
        Instant createdAt) {
}
