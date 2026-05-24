package com.huzma.sndr.model;

/**
 * Payload for {@code POST /v1/api-keys}.
 *
 * @param name        a human-readable label for the key
 * @param environment {@code live} or {@code test}, or {@code null} for the API default
 */
public record CreateApiKeyRequest(String name, String environment) {

    public CreateApiKeyRequest {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("'name' is required");
        }
    }

    public static CreateApiKeyRequest of(String name) {
        return new CreateApiKeyRequest(name, null);
    }

    public static CreateApiKeyRequest of(String name, String environment) {
        return new CreateApiKeyRequest(name, environment);
    }
}
