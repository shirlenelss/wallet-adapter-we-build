package org.webuild.wallet.controller;

import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.webuild.wallet.api.HandleRequest;
import org.webuild.wallet.api.HandleResponse;
import org.webuild.wallet.api.PollResponse;
import org.webuild.wallet.api.VciOfferResponse;
import org.webuild.wallet.api.VpRequestResponse;
import org.webuild.wallet.api.WP4LogsResponse;
import org.webuild.wallet.service.SessionStore;

/**
 * WP4 ITB harmonised adapter controller.
 *
 * Each endpoint accepts the WP4 contract request, forwards it to the real
 * wallet service (see wallet.real.base-url in application.properties), and
 * maps the response back to the WP4 expected shape.
 *
 * While the real wallet is not yet wired, every method returns a deterministic
 * mock response so the full ITB test flow can be exercised end-to-end.
 *
 * REPLACING THE MOCK:
 *   1. Inject a RestTemplate / WebClient bean.
 *   2. Find the "// TODO: call real wallet" comment in each method.
 *   3. Replace the mock block below it with an actual HTTP call to
 *      realWalletBaseUrl + <real wallet path>.
 *   4. Map the real wallet JSON response to the WP4 response record.
 */
@RestController
public class WP4AdapterController {

    private final SessionStore sessionStore;

    @Value("${wallet.real.base-url}")
    private String realWalletBaseUrl;

    public WP4AdapterController(SessionStore sessionStore) {
        this.sessionStore = sessionStore;
    }

    @GetMapping("/vci/offer")
    public ResponseEntity<VciOfferResponse> vciOffer(
            @RequestParam("session_id")       String sessionId,
            @RequestParam("flow")             String flow,
            @RequestParam("tx_code_required") String txCodeRequired,
            @RequestParam("credential_type")  String credentialType,
            @RequestParam("credential_format") String credentialFormat,
            @RequestParam("signature_type")   String signatureType) {

        sessionStore.appendLog(sessionId,
            "[vci/offer] flow=" + flow
            + " credentialType=" + credentialType
            + " credentialFormat=" + credentialFormat
            + " signatureType=" + signatureType
            + " txCodeRequired=" + txCodeRequired);

        // TODO: call real wallet

        String mockUri = "openid-credential-offer://?credential_offer_uri="
            + realWalletBaseUrl + "/credential-offer/" + sessionId
            + "?credentialType=" + credentialType
            + "&flow=" + flow;
        sessionStore.appendLog(sessionId, "[vci/offer] mock uri=" + mockUri);
        return ResponseEntity.ok(new VciOfferResponse(mockUri, "bW9ja19xcl9iYXNlNjQ="));
    }

    @GetMapping("/vp/request")
    public ResponseEntity<VpRequestResponse> vpRequest(
            @RequestParam("session_id")          String sessionId,
            @RequestParam("client_id_scheme")    String clientIdScheme,
            @RequestParam("profile")             String profile,
            @RequestParam("credential_profile")  String credentialProfile,
            @RequestParam("request_uri_method")  String requestUriMethod,
            @RequestParam("response_mode")       String responseMode,
            @RequestParam("tx_data")             String txData) {

        sessionStore.appendLog(sessionId,
            "[vp/request] clientIdScheme=" + clientIdScheme
            + " profile=" + profile
            + " credentialProfile=" + credentialProfile
            + " requestUriMethod=" + requestUriMethod
            + " responseMode=" + responseMode
            + " txData=" + txData);

        // TODO: call real wallet

        String mockUri = "openid4vp://?request_uri="
            + realWalletBaseUrl + "/vp/" + sessionId
            + "&client_id=" + clientIdScheme + "%3A" + "mock.wallet.local"
            + "&request_uri_method=" + requestUriMethod;
        sessionStore.appendLog(sessionId, "[vp/request] mock uri=" + mockUri);
        return ResponseEntity.ok(new VpRequestResponse(mockUri, "bW9ja19xcl9iYXNlNjQ="));
    }

    @PostMapping("/handle-request")
    public ResponseEntity<HandleResponse> handleRequest(@RequestBody HandleRequest request) {

        sessionStore.appendLog(request.sessionId(),
            "[handle-request] deepLink=" + request.deepLink()
            + (request.pin() != null ? " pin=***" : ""));

        // TODO: call real wallet

        sessionStore.appendLog(request.sessionId(), "[handle-request] mock: processed deepLink");
        return ResponseEntity.ok(
            new HandleResponse(request.sessionId(), "ok", Instant.now().toString()));
    }

    @GetMapping("/poll")
    public ResponseEntity<PollResponse> poll(
            @RequestParam("sessionId") String sessionId) {

        sessionStore.appendLog(sessionId, "[poll] status requested");

        // TODO: call real wallet

        sessionStore.appendLog(sessionId, "[poll] mock: returning SUCCESS");
        return ResponseEntity.ok(new PollResponse(sessionId, "SUCCESS"));
    }

    @GetMapping("/logs/{sessionId}")
    public ResponseEntity<WP4LogsResponse> logs(@PathVariable String sessionId) {

        sessionStore.appendLog(sessionId, "[logs] log fetch requested");

        String rawLogs = sessionStore.getLogs(sessionId);
        List<WP4LogsResponse.LogEntry> entries = java.util.Arrays.stream(rawLogs.split("\\n"))
            .filter(line -> !line.isBlank())
            .map(line -> {
                int end = line.indexOf(']');
                String ts = end > 1 ? line.substring(1, end) : Instant.now().toString();
                String msg = end > 1 ? line.substring(end + 2) : line;
                return new WP4LogsResponse.LogEntry("info", msg, ts);
            })
            .toList();

        return ResponseEntity.ok(new WP4LogsResponse(sessionId, entries));
    }
}
