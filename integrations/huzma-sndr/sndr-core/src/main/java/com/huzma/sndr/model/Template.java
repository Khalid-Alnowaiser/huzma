package com.huzma.sndr.model;

import java.time.Instant;

/** A versioned template returned by {@code POST /v1/templates}. */
public record Template(
        String id,
        String name,
        Integer version,
        String subject,
        String html,
        String text,
        Instant createdAt) {
}
