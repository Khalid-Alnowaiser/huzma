package com.huzma.sndr.exception;

/** Raised on HTTP 5xx — SNDR had a problem handling the request. */
public class SndrServerException extends SndrException {

    public SndrServerException(int statusCode, String code, String requestId, String message) {
        super(statusCode, code, requestId, message);
    }
}
