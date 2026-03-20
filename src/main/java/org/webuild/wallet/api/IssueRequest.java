package org.webuild.wallet.api;

public record IssueRequest(String credentialType, String sessionId, String signatureType) {
}
