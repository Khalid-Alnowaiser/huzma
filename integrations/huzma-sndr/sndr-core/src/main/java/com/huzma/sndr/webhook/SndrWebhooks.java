package com.huzma.sndr.webhook;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huzma.sndr.exception.SndrException;
import com.huzma.sndr.exception.SndrWebhookSignatureException;
import com.huzma.sndr.internal.SndrJson;
import com.huzma.sndr.model.WebhookEvent;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Verifies and parses SNDR webhook payloads.
 *
 * <p>Every payload is signed with HMAC-SHA256 using the endpoint's signing secret; the
 * hex-encoded signature arrives in the {@code X-Sndr-Signature} header.
 *
 * <pre>{@code
 * if (SndrWebhooks.isValid(rawBody, signatureHeader, signingSecret)) { ... }
 * WebhookEvent event = SndrWebhooks.parseEvent(rawBody, signatureHeader, signingSecret);
 * }</pre>
 */
public final class SndrWebhooks {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final ObjectMapper MAPPER = SndrJson.newObjectMapper();

    private SndrWebhooks() {
    }

    /**
     * Returns {@code true} if {@code signatureHeader} is a valid HMAC-SHA256 signature of
     * {@code payload} using {@code secret}. Comparison is constant-time.
     */
    public static boolean isValid(String payload, String signatureHeader, String secret) {
        if (payload == null || signatureHeader == null || secret == null) {
            return false;
        }
        String expected = computeSignature(payload, secret);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                signatureHeader.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Verifies the signature and parses the payload into a {@link WebhookEvent}.
     *
     * @throws SndrWebhookSignatureException if the signature does not match
     * @throws SndrException                 if the payload cannot be parsed
     */
    public static WebhookEvent parseEvent(String payload, String signatureHeader, String secret) {
        if (!isValid(payload, signatureHeader, secret)) {
            throw new SndrWebhookSignatureException("Webhook signature verification failed");
        }
        try {
            return MAPPER.readValue(payload, WebhookEvent.class);
        } catch (JsonProcessingException e) {
            throw new SndrException("Failed to parse webhook payload", e);
        }
    }

    private static String computeSignature(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            return hex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new SndrException("Unable to compute webhook signature", e);
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
