package com.example.poc.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.io.IOException;
import java.util.Map;

/** Playwright API client for exercising the demo GraphQL OTP mutation. */
public final class OtpGraphqlClient {
    private static final String VERIFY_OTP_MUTATION = """
            mutation VerifyOtp($input: OtpVerificationInput!) {
              verifyOtp(input: $input) {
                valid
                message
                destinationLabel
              }
            }
            """;
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() { };

    private final APIRequestContext request;
    private final String graphqlUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OtpGraphqlClient(APIRequestContext request, String baseUrl) {
        this.request = request;
        String normalizedBaseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
        this.graphqlUrl = normalizedBaseUrl + "/graphql";
    }

    public OtpResult verifyOtp(String customerId, String code) throws IOException {
        Map<String, Object> variables = Map.of("input", Map.of(
                "customerId", customerId,
                "code", code));
        Map<String, Object> requestBody = Map.of(
                "query", VERIFY_OTP_MUTATION,
                "variables", variables);

        APIResponse response = request.post(graphqlUrl,
                RequestOptions.create().setData(requestBody));
        try {
            if (response.status() != 200) {
                throw new IllegalStateException("GraphQL OTP request failed with HTTP " + response.status());
            }

            Map<String, Object> result = objectMapper.readValue(response.text(), MAP_TYPE);
            if (result.containsKey("errors")) {
                throw new IllegalStateException("GraphQL OTP request returned errors: " + result.get("errors"));
            }
            Map<String, Object> data = asObjectMap(result.get("data"), "GraphQL response has no data object.");
            Map<String, Object> otp = asObjectMap(data.get("verifyOtp"), "GraphQL response has no verifyOtp result.");
            return new OtpResult(
                    Boolean.TRUE.equals(otp.get("valid")),
                    String.valueOf(otp.get("message")),
                    String.valueOf(otp.get("destinationLabel")));
        } finally {
            response.dispose();
        }
    }

    private static Map<String, Object> asObjectMap(Object value, String errorMessage) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalStateException(errorMessage);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> typedMap = (Map<String, Object>) map;
        return typedMap;
    }

    public record OtpResult(boolean valid, String message, String destinationLabel) { }
}
