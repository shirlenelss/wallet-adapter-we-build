package org.webuild.wallet.api;

/**
 * Response shape for GET /vp/request as expected by WP4 ITB.
 * uri  - the openid4vp:// deep link
 * qr   - base64-encoded PNG/SVG QR code (optional)
 */
public record VpRequestResponse(String uri, String qr) {
}

