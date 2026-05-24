package com.huzma.sndr.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Payload for {@code POST /v1/send}. Immutable; build with {@link #builder()}:
 *
 * <pre>{@code
 * SendEmailRequest request = SendEmailRequest.builder()
 *     .from("hello@example.com")
 *     .to("user@example.com")
 *     .subject("Welcome")
 *     .html("<h1>Hello</h1>")
 *     .build();
 * }</pre>
 */
public record SendEmailRequest(
        String from,
        List<String> to,
        List<String> cc,
        List<String> bcc,
        String replyTo,
        String subject,
        String html,
        String text) {

    public SendEmailRequest {
        if (from == null || from.isBlank()) {
            throw new IllegalArgumentException("'from' is required");
        }
        if (to == null || to.isEmpty()) {
            throw new IllegalArgumentException("'to' must contain at least one recipient");
        }
        to = List.copyOf(to);
        cc = cc == null ? null : List.copyOf(cc);
        bcc = bcc == null ? null : List.copyOf(bcc);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private String from;
        private final List<String> to = new ArrayList<>();
        private List<String> cc;
        private List<String> bcc;
        private String replyTo;
        private String subject;
        private String html;
        private String text;

        private Builder() {
        }

        public Builder from(String from) {
            this.from = from;
            return this;
        }

        public Builder to(String... recipients) {
            this.to.addAll(Arrays.asList(recipients));
            return this;
        }

        public Builder to(Collection<String> recipients) {
            this.to.addAll(recipients);
            return this;
        }

        public Builder cc(String... recipients) {
            this.cc = new ArrayList<>(Arrays.asList(recipients));
            return this;
        }

        public Builder bcc(String... recipients) {
            this.bcc = new ArrayList<>(Arrays.asList(recipients));
            return this;
        }

        public Builder replyTo(String replyTo) {
            this.replyTo = replyTo;
            return this;
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder html(String html) {
            this.html = html;
            return this;
        }

        public Builder text(String text) {
            this.text = text;
            return this;
        }

        public SendEmailRequest build() {
            return new SendEmailRequest(from, to, cc, bcc, replyTo, subject, html, text);
        }
    }
}
