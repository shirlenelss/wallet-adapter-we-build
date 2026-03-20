package org.webuild.wallet.api;

/**
 * Response shape for GET /poll as expected by WP4 ITB.
 * status - PENDING | SUCCESS | FAIL
 */
public record PollResponse(String sessionId, String status) {
}

