package com.huzma.sndr.exception;

/** Raised on HTTP 400/422 — the request payload was rejected (e.g. {@code invalid_recipient}). */
public class SndrValidationException extends SndrException {

    public SndrValidationException(int statusCode, String code, String requestId, String message) {
        super(statusCode, code, requestId, message);
    }
}
