package org.webuild.wallet.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class IssuerMockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void vciOffer_returnsUriAndQr() throws Exception {
        mockMvc.perform(get("/vci/offer")
                .param("session_id", "test-session-01")
                .param("flow", "authorization_code")
                .param("tx_code_required", "false")
                .param("credential_type", "urn:eu.europa.ec.eudi:pid:1")
                .param("credential_format", "sd-jwt")
                .param("signature_type", "x509"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uri", containsString("openid-credential-offer://")))
            .andExpect(jsonPath("$.qr").isNotEmpty());
    }

    @Test
    void vpRequest_returnsUriAndQr() throws Exception {
        mockMvc.perform(get("/vp/request")
                .param("session_id", "test-session-02")
                .param("client_id_scheme", "x509")
                .param("profile", "dcql")
                .param("credential_profile", "pid")
                .param("request_uri_method", "post")
                .param("response_mode", "direct_post")
                .param("tx_data", "false"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uri", containsString("openid4vp://")))
            .andExpect(jsonPath("$.qr").isNotEmpty());
    }

    @Test
    void handleRequest_returnsOkStatus() throws Exception {
        String body = """
            {
              "deepLink": "openid4vci://?credential_offer_uri=https://mock.issuer/offer/123",
              "sessionId": "test-session-03"
            }
            """;

        mockMvc.perform(post("/handle-request")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId", is("test-session-03")))
            .andExpect(jsonPath("$.status", is("ok")))
            .andExpect(jsonPath("$.updatedAt").isNotEmpty());
    }

    @Test
    void poll_returnsSuccess() throws Exception {
        mockMvc.perform(get("/poll").param("sessionId", "test-session-04"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId", is("test-session-04")))
            .andExpect(jsonPath("$.status", is("SUCCESS")));
    }

    @Test
    void logs_returnsStructuredEntries() throws Exception {
        mockMvc.perform(get("/poll").param("sessionId", "test-session-05"));

        mockMvc.perform(get("/logs/test-session-05"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId", is("test-session-05")))
            .andExpect(jsonPath("$.logs").isArray())
            .andExpect(jsonPath("$.logs[0].level", is("info")))
            .andExpect(jsonPath("$.logs[0].message").isNotEmpty())
            .andExpect(jsonPath("$.logs[0].timestamp").isNotEmpty());
    }
}
