package com.huzma.sndr.exception;

/** Raised on HTTP 429 — too many requests. */
public class SndrRateLimitException extends SndrException {

    private final Long retryAfterSeconds;

    public SndrRateLimitException(int statusCode, String code, String requestId, String message, Long retryAfterSeconds) {
        super(statusCode, code, requestId, message);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    /** Value of the {@code Retry-After} header in seconds, or {@code null} if absent. */
    public Long retryAfterSeconds() {
        return retryAfterSeconds;
    }
}
