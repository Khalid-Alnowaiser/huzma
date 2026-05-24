package com.huzma.sndr.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Lifecycle events delivered to webhook endpoints. */
public enum WebhookEventType {

    EMAIL_QUEUED("email.queued"),
    EMAIL_DELIVERED("email.delivered"),
    EMAIL_BOUNCED("email.bounced"),
    EMAIL_FAILED("email.failed"),
    EMAIL_COMPLAINED("email.complained"),

    /** Any event type not recognised by this version of the client. */
    UNKNOWN("unknown");

    private final String wireName;

    WebhookEventType(String wireName) {
        this.wireName = wireName;
    }

    /** The over-the-wire value, e.g. {@code email.delivered}. */
    @JsonValue
    public String wireName() {
        return wireName;
    }

    @JsonCreator
    public static WebhookEventType from(String value) {
        for (WebhookEventType type : values()) {
            if (type.wireName.equals(value)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
