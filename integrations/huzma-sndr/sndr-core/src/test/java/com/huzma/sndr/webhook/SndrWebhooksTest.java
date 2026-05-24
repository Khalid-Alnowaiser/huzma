package com.huzma.sndr.webhook;

import com.huzma.sndr.exception.SndrWebhookSignatureException;
import com.huzma.sndr.model.WebhookEvent;
import com.huzma.sndr.model.WebhookEventType;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SndrWebhooksTest {

    private static final String SECRET = "whsec_test_secret";
    private static final String PAYLOAD = """
            {"id":"evt_1","type":"email.delivered","created_at":"2026-05-24T09:00:00Z","data":{"email_id":"em_9"}}""";

    @Test
    void isValid_acceptsCorrectSignature() {
        assertThat(SndrWebhooks.isValid(PAYLOAD, sign(PAYLOAD, SECRET), SECRET)).isTrue();
    }

    @Test
    void isValid_rejectsTamperedPayload() {
        String signature = sign(PAYLOAD, SECRET);
        assertThat(SndrWebhooks.isValid(PAYLOAD + " ", signature, SECRET)).isFalse();
    }

    @Test
    void isValid_rejectsWrongSecret() {
        assertThat(SndrWebhooks.isValid(PAYLOAD, sign(PAYLOAD, "other"), SECRET)).isFalse();
    }

    @Test
    void isValid_rejectsNulls() {
        assertThat(SndrWebhooks.isValid(null, "sig", SECRET)).isFalse();
        assertThat(SndrWebhooks.isValid(PAYLOAD, null, SECRET)).isFalse();
        assertThat(SndrWebhooks.isValid(PAYLOAD, "sig", null)).isFalse();
    }

    @Test
    void parseEvent_returnsTypedEvent() {
        WebhookEvent event = SndrWebhooks.parseEvent(PAYLOAD, sign(PAYLOAD, SECRET), SECRET);

        assertThat(event.id()).isEqualTo("evt_1");
        assertThat(event.type()).isEqualTo(WebhookEventType.EMAIL_DELIVERED);
        assertThat(event.createdAt()).isNotNull();
        assertThat(event.data()).containsEntry("email_id", "em_9");
    }

    @Test
    void parseEvent_throwsOnBadSignature() {
        assertThatThrownBy(() -> SndrWebhooks.parseEvent(PAYLOAD, "deadbeef", SECRET))
                .isInstanceOf(SndrWebhookSignatureException.class);
    }

    @Test
    void unknownEventType_mapsToUnknown() {
        String payload = """
                {"id":"evt_2","type":"email.opened","created_at":"2026-05-24T09:00:00Z","data":{}}""";
        WebhookEvent event = SndrWebhooks.parseEvent(payload, sign(payload, SECRET), SECRET);
        assertThat(event.type()).isEqualTo(WebhookEventType.UNKNOWN);
    }

    private static String sign(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
