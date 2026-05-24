package com.huzma.sndr.model;

/**
 * Query parameters for {@code GET /v1/emails}. Both fields are optional.
 *
 * @param limit  page size, or {@code null} for the API default
 * @param cursor opaque cursor from a previous {@link EmailPage#nextCursor()}, or {@code null}
 */
public record EmailListRequest(Integer limit, String cursor) {

    /** An empty query — first page, default page size. */
    public static EmailListRequest first() {
        return new EmailListRequest(null, null);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private Integer limit;
        private String cursor;

        private Builder() {
        }

        public Builder limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        public Builder cursor(String cursor) {
            this.cursor = cursor;
            return this;
        }

        public EmailListRequest build() {
            return new EmailListRequest(limit, cursor);
        }
    }
}
