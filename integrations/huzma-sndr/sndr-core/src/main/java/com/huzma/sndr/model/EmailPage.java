package com.huzma.sndr.model;

import java.util.List;

/**
 * A page of {@link Email} results from {@code GET /v1/emails}.
 *
 * @param data       the emails in this page
 * @param hasMore    whether another page is available
 * @param nextCursor cursor to pass as {@code cursor} to fetch the next page, or {@code null}
 */
public record EmailPage(List<Email> data, boolean hasMore, String nextCursor) {
}
