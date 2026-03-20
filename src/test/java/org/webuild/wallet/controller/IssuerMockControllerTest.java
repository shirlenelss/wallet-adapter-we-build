package org.webuild.wallet.controller;

import static org.hamcrest.Matchers.containsString;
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
    void pa01FlowEndpointsReturnExpectedShapes() throws Exception {
        String body = "{\"sessionId\":\"session-123\",\"credentialType\":\"test-credential\"}";

        mockMvc.perform(post("/offer-no-code")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.qrCode").isNotEmpty())
            .andExpect(jsonPath("$.qrCodeType").value("text/plain"))
            .andExpect(jsonPath("$.vpCode").isNotEmpty());

        mockMvc.perform(post("/issueStatus")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sessionId\":\"session-123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"));

        mockMvc.perform(post("/logs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sessionId\":\"session-123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.logs").isNotEmpty());
    }

    @Test
    void ac01EndpointAcceptsSignatureTypeAndReturnsOfferShape() throws Exception {
        String body = "{\"sessionId\":\"session-ac-01\",\"credentialType\":\"urn:eu.europa.ec.eudi:pid:1\",\"signatureType\":\"x509\"}";

        mockMvc.perform(post("/offer-code-sd-jwt")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.qrCode").isNotEmpty())
            .andExpect(jsonPath("$.qrCodeType").value("text/plain"))
            .andExpect(jsonPath("$.vpCode", containsString("signatureType=x509")));
    }
}
