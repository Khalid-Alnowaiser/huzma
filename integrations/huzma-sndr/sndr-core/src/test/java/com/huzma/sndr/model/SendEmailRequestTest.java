package com.huzma.sndr.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huzma.sndr.internal.SndrJson;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SendEmailRequestTest {

    private final ObjectMapper mapper = SndrJson.newObjectMapper();

    @Test
    void builder_collectsRecipientsAndFields() {
        SendEmailRequest request = SendEmailRequest.builder()
                .from("hello@example.com")
                .to("a@example.com", "b@example.com")
                .cc("c@example.com")
                .replyTo("reply@example.com")
                .subject("Welcome")
                .html("<h1>Hi</h1>")
                .build();

        assertThat(request.from()).isEqualTo("hello@example.com");
        assertThat(request.to()).containsExactly("a@example.com", "b@example.com");
        assertThat(request.cc()).containsExactly("c@example.com");
        assertThat(request.replyTo()).isEqualTo("reply@example.com");
    }

    @Test
    void build_requiresFrom() {
        assertThatThrownBy(() -> SendEmailRequest.builder().to("a@example.com").subject("x").build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("from");
    }

    @Test
    void build_requiresAtLeastOneRecipient() {
        assertThatThrownBy(() -> SendEmailRequest.builder().from("a@example.com").subject("x").build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("to");
    }

    @Test
    void recipientsAreImmutable() {
        SendEmailRequest request = SendEmailRequest.builder()
                .from("a@example.com").to("b@example.com").build();
        assertThatThrownBy(() -> request.to().add("c@example.com"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void serializesToSnakeCaseWithoutNulls() throws Exception {
        SendEmailRequest request = SendEmailRequest.builder()
                .from("hello@example.com")
                .to("user@example.com")
                .replyTo("reply@example.com")
                .subject("Welcome")
                .html("<h1>Hi</h1>")
                .build();

        String json = mapper.writeValueAsString(request);

        assertThat(json).contains("\"reply_to\":\"reply@example.com\"");
        assertThat(json).contains("\"from\":\"hello@example.com\"");
        assertThat(json).contains("\"to\":[\"user@example.com\"]");
        // unset optional fields are omitted
        assertThat(json).doesNotContain("\"cc\"");
        assertThat(json).doesNotContain("\"bcc\"");
        assertThat(json).doesNotContain("\"text\"");
    }
}
