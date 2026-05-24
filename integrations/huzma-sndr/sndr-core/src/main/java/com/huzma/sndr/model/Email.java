package com.huzma.sndr.model;

import java.time.Instant;
import java.util.List;

/** A sent email, as returned by {@code GET /v1/emails} and {@code GET /v1/emails/:id}. */
public record Email(
        String id,
        String from,
        List<String> to,
        List<String> cc,
        List<String> bcc,
        String subject,
        String html,
        String text,
        String status,
        Instant createdAt) {
}
