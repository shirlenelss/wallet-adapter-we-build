package org.webuild.wallet.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class SessionStore {

    private final Map<String, List<String>> logsBySession = new ConcurrentHashMap<>();

    public void appendLog(String sessionId, String message) {
        logsBySession.computeIfAbsent(sessionId, ignored -> new ArrayList<>())
            .add("[" + Instant.now() + "] " + message);
    }

    public String getLogs(String sessionId) {
        return String.join("\n",
            logsBySession.getOrDefault(sessionId, List.of("No logs for session " + sessionId)));
    }

    public List<String> getLogEntries(String sessionId) {
        return logsBySession.getOrDefault(sessionId,
            List.of("[" + Instant.now() + "] No logs for session " + sessionId));
    }
}
