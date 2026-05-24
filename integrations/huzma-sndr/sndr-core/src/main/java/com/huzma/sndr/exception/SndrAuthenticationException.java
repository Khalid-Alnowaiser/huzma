package com.huzma.sndr.exception;

/** Raised on HTTP 401 — the API key is missing or invalid. */
public class SndrAuthenticationException extends SndrException {

    public SndrAuthenticationException(int statusCode, String code, String requestId, String message) {
        super(statusCode, code, requestId, message);
    }
}
