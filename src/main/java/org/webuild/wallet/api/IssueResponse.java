package org.webuild.wallet.api;

public record IssueResponse(String qrCode, String qrCodeType, String vpCode) {
}

