package com.example.poc;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/** A per-scenario WireMock service that accepts only the documented synthetic demo OTP. */
public final class OtpMockService {
    public static final String DEMO_CUSTOMER_ID = "DEMO-CUSTOMER-001";
    public static final String VALID_DEMO_OTP = "246810";

    private final WireMockServer server = new WireMockServer(wireMockConfig().dynamicPort());

    public void start() {
        server.start();
        server.stubFor(post(urlPathEqualTo("/otp/verify"))
                .withRequestBody(matchingJsonPath("$.customerId", equalTo(DEMO_CUSTOMER_ID)))
                .withRequestBody(matchingJsonPath("$.code", equalTo(VALID_DEMO_OTP)))
                .atPriority(1)
                .willReturn(jsonResponse(200,
                        "{\"valid\":true,\"message\":\"OTP verified for demo fixture\","
                                + "\"destinationLabel\":\"DEMO-CHANNEL\"}")));

        server.stubFor(post(urlPathEqualTo("/otp/verify"))
                .atPriority(10)
                .willReturn(jsonResponse(200,
                        "{\"valid\":false,\"message\":\"OTP rejected for demo fixture\","
                                + "\"destinationLabel\":\"DEMO-CHANNEL\"}")));
    }

    public String baseUrl() {
        if (!server.isRunning()) {
            throw new IllegalStateException("OTP mock service has not been started.");
        }
        return server.baseUrl();
    }

    public int verificationRequestCount() {
        return server.findAll(postRequestedFor(urlPathEqualTo("/otp/verify"))).size();
    }

    public void stop() {
        if (server.isRunning()) {
            server.stop();
        }
    }

    private static ResponseDefinitionBuilder jsonResponse(int status, String body) {
        return aResponse()
                .withStatus(status)
                .withHeader("Content-Type", "application/json; charset=utf-8")
                .withHeader("Cache-Control", "no-store")
                .withBody(body);
    }
}
