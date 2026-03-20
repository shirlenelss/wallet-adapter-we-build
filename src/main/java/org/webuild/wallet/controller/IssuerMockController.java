package org.webuild.wallet.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.webuild.wallet.api.IssueRequest;
import org.webuild.wallet.api.IssueResponse;
import org.webuild.wallet.api.LogsResponse;
import org.webuild.wallet.api.SessionRequest;
import org.webuild.wallet.api.StatusResponse;
import org.webuild.wallet.service.SessionStore;

@RestController
public class IssuerMockController {

    private final SessionStore sessionStore;

    public IssuerMockController(SessionStore sessionStore) {
        this.sessionStore = sessionStore;
    }

    @PostMapping({"/offer-no-code", "/offer-code-sd-jwt"})
    public ResponseEntity<IssueResponse> issuePost(@RequestBody(required = false) IssueRequest request,
                                                   @RequestParam(value = "sessionId", required = false) String sessionId,
                                                   @RequestParam(value = "credentialType", required = false) String credentialType,
                                                   @RequestParam(value = "signatureType", required = false) String signatureType) {
        return ResponseEntity.ok(issueInternal(
            resolveSessionId(request == null ? null : request.sessionId(), sessionId),
            resolveCredentialType(request == null ? null : request.credentialType(), credentialType),
            resolveSignatureType(request == null ? null : request.signatureType(), signatureType)
        ));
    }

    @GetMapping({"/offer-no-code", "/offer-code-sd-jwt"})
    public ResponseEntity<IssueResponse> issueGet(@RequestParam(value = "sessionId", required = false) String sessionId,
                                                  @RequestParam(value = "credentialType", required = false) String credentialType,
                                                  @RequestParam(value = "signatureType", required = false) String signatureType) {
        return ResponseEntity.ok(issueInternal(
            resolveSessionId(null, sessionId),
            resolveCredentialType(null, credentialType),
            resolveSignatureType(null, signatureType)
        ));
    }

    @PostMapping("/issueStatus")
    public ResponseEntity<StatusResponse> statusPost(@RequestBody(required = false) SessionRequest request,
                                                     @RequestParam(value = "sessionId", required = false) String sessionId) {
        return ResponseEntity.ok(statusInternal(resolveSessionId(request == null ? null : request.sessionId(), sessionId)));
    }

    @GetMapping("/issueStatus")
    public ResponseEntity<StatusResponse> statusGet(@RequestParam(value = "sessionId", required = false) String sessionId) {
        return ResponseEntity.ok(statusInternal(resolveSessionId(null, sessionId)));
    }

    @PostMapping("/logs")
    public ResponseEntity<LogsResponse> logsPost(@RequestBody(required = false) SessionRequest request,
                                                 @RequestParam(value = "sessionId", required = false) String sessionId) {
        return ResponseEntity.ok(logsInternal(resolveSessionId(request == null ? null : request.sessionId(), sessionId)));
    }

    @GetMapping("/logs")
    public ResponseEntity<LogsResponse> logsGet(@RequestParam(value = "sessionId", required = false) String sessionId) {
        return ResponseEntity.ok(logsInternal(resolveSessionId(null, sessionId)));
    }

    private IssueResponse issueInternal(String sessionId, String credentialType, String signatureType) {
        sessionStore.appendLog(sessionId,
            "issuance offer requested for credentialType=" + credentialType + ", signatureType=" + signatureType);
        // TODO: call real wallet URL
        // map response -> IssueResponse(qrCode, qrCodeType, vpCode)
        // append logs for traceability
        return new IssueResponse(
            "https://wallet-we-build.local/qr/" + sessionId,
            "text/plain",
            "vci://issue?sessionId=" + sessionId + "&credentialType=" + credentialType + "&signatureType=" + signatureType
        );
    }

    private StatusResponse statusInternal(String sessionId) {
        sessionStore.appendLog(sessionId, "issueStatus requested");
        return new StatusResponse("success", sessionId);
    }

    private LogsResponse logsInternal(String sessionId) {
        sessionStore.appendLog(sessionId, "logs requested");
        return new LogsResponse(sessionStore.getLogs(sessionId), sessionId);
    }

    private String resolveSessionId(String bodyValue, String queryValue) {
        if (bodyValue != null && !bodyValue.isBlank()) {
            return bodyValue;
        }
        if (queryValue != null && !queryValue.isBlank()) {
            return queryValue;
        }
        return "demo-session";
    }

    private String resolveCredentialType(String bodyValue, String queryValue) {
        if (bodyValue != null && !bodyValue.isBlank()) {
            return bodyValue;
        }
        if (queryValue != null && !queryValue.isBlank()) {
            return queryValue;
        }
        return "generic-credential";
    }

    private String resolveSignatureType(String bodyValue, String queryValue) {
        if (bodyValue != null && !bodyValue.isBlank()) {
            return bodyValue;
        }
        if (queryValue != null && !queryValue.isBlank()) {
            return queryValue;
        }
        return "x509";
    }
}
