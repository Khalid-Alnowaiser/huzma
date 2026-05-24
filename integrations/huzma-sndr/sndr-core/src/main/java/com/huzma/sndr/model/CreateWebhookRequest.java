package com.huzma.sndr.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/** Payload for {@code POST /v1/webhooks}. */
public record CreateWebhookRequest(String url, List<String> events) {

    public CreateWebhookRequest {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("'url' is required");
        }
        if (events == null || events.isEmpty()) {
            throw new IllegalArgumentException("'events' must contain at least one event");
        }
        events = List.copyOf(events);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private String url;
        private final List<String> events = new ArrayList<>();

        private Builder() {
        }

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public Builder events(String... events) {
            this.events.addAll(Arrays.asList(events));
            return this;
        }

        public Builder events(Collection<String> events) {
            this.events.addAll(events);
            return this;
        }

        /** Add an event by its typed enum value (uses the over-the-wire name). */
        public Builder event(WebhookEventType type) {
            this.events.add(type.wireName());
            return this;
        }

        public CreateWebhookRequest build() {
            return new CreateWebhookRequest(url, events);
        }
    }
}
