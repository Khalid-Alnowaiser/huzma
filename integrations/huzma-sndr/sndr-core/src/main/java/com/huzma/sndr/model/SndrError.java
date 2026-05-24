package com.huzma.sndr.model;

/**
 * The structured error payload returned by SNDR, found under the {@code error} key:
 *
 * <pre>{@code
 * { "error": { "code": "...", "message": "...", "request_id": "..." } }
 * }</pre>
 */
public record SndrError(String code, String message, String requestId) {
}
