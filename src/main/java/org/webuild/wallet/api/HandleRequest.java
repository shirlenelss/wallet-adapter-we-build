package org.webuild.wallet.api;

/**
 * Request body for POST /handle-request (holder role).
 * deepLink  - full openid4vci:// or openid4vp:// deep link
 * sessionId - correlation id from WP4 ITB
 * pin       - optional transaction code / PIN for pre-auth flows
 */
public record HandleRequest(String deepLink, String sessionId, String pin) {
}

