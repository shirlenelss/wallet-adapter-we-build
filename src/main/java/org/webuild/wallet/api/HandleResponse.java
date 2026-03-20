package org.webuild.wallet.api;

/**
 * Response shape for POST /handle-request as expected by WP4 ITB.
 * sessionId - correlation id
 * status    - "ok" on success
 * updatedAt - ISO-8601 timestamp
 */
public record HandleResponse(String sessionId, String status, String updatedAt) {
}

