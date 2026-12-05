package com.example.poc.api;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.APIRequestContext;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TransferApiClient {
    private static final Pattern COUNT_PATTERN =
            Pattern.compile("\"successfulTransfers\"\\s*:\\s*(\\d+)");
    private static final Pattern REFERENCE_PATTERN =
            Pattern.compile("\"lastReference\"\\s*:\\s*(null|\"([^\"]+)\")");

    private final APIRequestContext request;
    private final String baseUrl;

    public TransferApiClient(APIRequestContext request, String baseUrl) {
        this.request = request;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public void resetState() throws IOException {
        APIResponse response = request.post(baseUrl + "/api/state/reset");
        try {
            if (response.status() != 200) {
                throw new IllegalStateException("Could not reset demo API state. HTTP " + response.status());
            }
        } finally {
            response.dispose();
        }
    }

    public int successfulTransferCount() throws IOException {
        String body = getStateBody();
        Matcher matcher = COUNT_PATTERN.matcher(body);
        if (!matcher.find()) {
            throw new IllegalStateException("API state response did not contain successfulTransfers.");
        }
        return Integer.parseInt(matcher.group(1));
    }

    public String lastReference() throws IOException {
        String body = getStateBody();
        Matcher matcher = REFERENCE_PATTERN.matcher(body);
        if (!matcher.find() || matcher.group(1).equals("null")) {
            return null;
        }
        return matcher.group(2);
    }

    private String getStateBody() throws IOException {
        APIResponse response = request.get(baseUrl + "/api/state");
        try {
            if (response.status() != 200) {
                throw new IllegalStateException("Could not read demo API state. HTTP " + response.status());
            }
            return response.text();
        } finally {
            response.dispose();
        }
    }
}
