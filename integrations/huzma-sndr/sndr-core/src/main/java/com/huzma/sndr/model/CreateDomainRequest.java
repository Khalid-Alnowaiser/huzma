package com.huzma.sndr.model;

import java.util.Objects;

/** Payload for {@code POST /v1/domains}. */
public record CreateDomainRequest(String name) {

    public CreateDomainRequest {
        Objects.requireNonNull(name, "'name' is required");
    }

    public static CreateDomainRequest of(String name) {
        return new CreateDomainRequest(name);
    }
}
