package com.huzma.sndr.exception;

/**
 * Base type for every error raised by the SNDR client.
 *
 * <p>Carries the HTTP status, the provider error {@code code}, and the {@code request_id}
 * when they are available, so callers never have to inspect raw HTTP exceptions.
 */
public class SndrException extends RuntimeException {

    private final int statusCode;
    private final String code;
    private final String requestId;

    public SndrException(String message) {
        this(0, null, null, message, null);
    }

    public SndrException(String message, Throwable cause) {
        this(0, null, null, message, cause);
    }

    public SndrException(int statusCode, String code, String requestId, String message) {
        this(statusCode, code, requestId, message, null);
    }

    public SndrException(int statusCode, String code, String requestId, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.code = code;
        this.requestId = requestId;
    }

    /** HTTP status code, or {@code 0} if the failure happened before a response was received. */
    public int statusCode() {
        return statusCode;
    }

    /** Provider error code (e.g. {@code invalid_recipient}), or {@code null} if unknown. */
    public String code() {
        return code;
    }

    /** Provider request id for support/debugging, or {@code null} if unknown. */
    public String requestId() {
        return requestId;
    }
}
