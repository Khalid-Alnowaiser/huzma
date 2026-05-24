package com.huzma.sndr.model;

import java.time.Instant;
import java.util.List;

/** A sending domain returned by {@code POST /v1/domains}. */
public record Domain(
        String id,
        String name,
        String status,
        List<DnsRecord> dnsRecords,
        Instant createdAt) {
}
