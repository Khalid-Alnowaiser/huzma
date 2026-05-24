package com.huzma.sndr.model;

/** Result of {@code POST /v1/send}. */
public record SendEmailResponse(String id, String status) {
}
