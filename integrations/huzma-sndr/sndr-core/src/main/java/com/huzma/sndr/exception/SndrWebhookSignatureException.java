package com.huzma.sndr.exception;

/** Raised when a webhook payload fails HMAC-SHA256 signature verification. */
public class SndrWebhookSignatureException extends SndrException {

    public SndrWebhookSignatureException(String message) {
        super(message);
    }
}
