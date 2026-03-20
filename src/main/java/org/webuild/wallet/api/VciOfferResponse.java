package org.webuild.wallet.api;

/**
 * Response shape for GET /vci/offer as expected by WP4 ITB.
 * uri  - the openid-credential-offer:// deep link
 * qr   - base64-encoded PNG/SVG QR code (optional)
 */
public record VciOfferResponse(String uri, String qr) {
}

