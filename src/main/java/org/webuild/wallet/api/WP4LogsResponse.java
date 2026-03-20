package org.webuild.wallet.api;

import java.util.List;

/**
 * Response shape for GET /logs/{sessionId} as expected by WP4 ITB.
 * logs - list of structured log entries
 */
public record WP4LogsResponse(String sessionId, List<LogEntry> logs) {

    public record LogEntry(String level, String message, String timestamp) {
    }
}

