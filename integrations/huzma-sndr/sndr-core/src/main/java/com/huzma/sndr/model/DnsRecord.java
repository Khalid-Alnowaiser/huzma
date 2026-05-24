package com.huzma.sndr.model;

/** A DNS record that must be added to verify a sending {@link Domain}. */
public record DnsRecord(String type, String name, String value, String status) {
}
