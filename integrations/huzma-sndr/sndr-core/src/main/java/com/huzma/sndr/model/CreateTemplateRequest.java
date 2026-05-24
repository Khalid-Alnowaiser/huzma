package com.huzma.sndr.model;

/** Payload for {@code POST /v1/templates}. */
public record CreateTemplateRequest(
        String name,
        String subject,
        String html,
        String text) {

    public CreateTemplateRequest {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("'name' is required");
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private String name;
        private String subject;
        private String html;
        private String text;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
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

        public CreateTemplateRequest build() {
            return new CreateTemplateRequest(name, subject, html, text);
        }
    }
}
