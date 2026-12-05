package com.example.poc;

import com.example.poc.api.OtpGraphqlService;
import com.example.poc.testdata.DemoTestUsers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public final class DemoBankServer {
    private static final String SESSION_COOKIE = "DEMO_SESSION";
    private final OtpGraphqlService otpGraphqlService;
    private final Set<String> activeSessions = ConcurrentHashMap.newKeySet();
    private final AtomicInteger successfulTransfers = new AtomicInteger();
    private final AtomicInteger nextReference = new AtomicInteger(1000);
    private volatile String lastReference;
    private HttpServer server;
    private ExecutorService executor;
    private String baseUrl;

    public DemoBankServer(String otpServiceBaseUrl) {
        this.otpGraphqlService = new OtpGraphqlService(otpServiceBaseUrl);
    }

    public synchronized void start(int port) throws IOException {
        if (server != null) {
            return;
        }

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        executor = Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, "demo-bank-http");
            thread.setDaemon(true);
            return thread;
        });
        server.setExecutor(executor);
        server.createContext("/api/login", this::handleLogin);
        server.createContext("/dashboard", this::handleDashboardPage);
        server.createContext("/transfer", this::handleTransferPage);
        server.createContext("/graphql", this::handleGraphql);
        server.createContext("/api/transfers", this::handleTransfer);
        server.createContext("/api/state", this::handleState);
        server.createContext("/", this::handleIndex);
        server.start();

        int actualPort = server.getAddress().getPort();
        baseUrl = "http://127.0.0.1:" + actualPort;
    }

    public synchronized void stop() {
        if (server == null) {
            return;
        }
        server.stop(0);
        executor.shutdownNow();
        server = null;
        executor = null;
        baseUrl = null;
    }

    public String baseUrl() {
        if (baseUrl == null) {
            throw new IllegalStateException("Demo server has not been started.");
        }
        return baseUrl;
    }

    private void resetState() {
        successfulTransfers.set(0);
        nextReference.set(1000);
        lastReference = null;
    }

    public static void main(String[] args) throws Exception {
        OtpMockService otpMockService = new OtpMockService();
        otpMockService.start();
        DemoBankServer server = new DemoBankServer(otpMockService.baseUrl());
        server.start(8080);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
            otpMockService.stop();
        }));
        System.out.println("Local demo app is running at " + server.baseUrl());
        System.out.println("Local OTP WireMock service is running at " + otpMockService.baseUrl());
        new CountDownLatch(1).await();
    }

    private void handleGraphql(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            respond(exchange, 405, "application/json; charset=utf-8",
                    "{\"errors\":[{\"message\":\"Use POST for GraphQL requests.\"}]}");
            return;
        }

        String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String responseBody = otpGraphqlService.execute(requestBody);
        respond(exchange, 200, "application/json; charset=utf-8", responseBody);
    }

    private void handleIndex(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            respond(exchange, 405, "text/plain; charset=utf-8", "Method not allowed");
            return;
        }

        serveResource(exchange, "/demo/login.html", "text/html; charset=utf-8");
    }

    private void handleDashboardPage(HttpExchange exchange) throws IOException {
        if (!isAuthenticated(exchange)) {
            redirectToLogin(exchange);
            return;
        }
        serveResource(exchange, "/demo/dashboard.html", "text/html; charset=utf-8");
    }

    private void handleTransferPage(HttpExchange exchange) throws IOException {
        if (!isAuthenticated(exchange)) {
            redirectToLogin(exchange);
            return;
        }
        serveResource(exchange, "/demo/index.html", "text/html; charset=utf-8");
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            respond(exchange, 405, "application/json; charset=utf-8", "{\"message\":\"Method not allowed\"}");
            return;
        }

        String formBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> form = parseForm(formBody);
        var demoUser = DemoTestUsers.validUser();
        if (!demoUser.username().equals(form.get("username"))
                || !demoUser.password().equals(form.get("password"))) {
            respond(exchange, 401, "application/json; charset=utf-8",
                    "{\"authenticated\":false,\"message\":\"Invalid demo username or password.\"}");
            return;
        }

        String sessionId = UUID.randomUUID().toString();
        activeSessions.add(sessionId);
        exchange.getResponseHeaders().add("Set-Cookie",
                SESSION_COOKIE + "=" + sessionId + "; Path=/; HttpOnly; SameSite=Strict");
        respond(exchange, 200, "application/json; charset=utf-8", "{\"authenticated\":true}");
    }

    private boolean isAuthenticated(HttpExchange exchange) {
        String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookieHeader == null) {
            return false;
        }
        for (String cookie : cookieHeader.split(";")) {
            String[] parts = cookie.trim().split("=", 2);
            if (parts.length == 2 && SESSION_COOKIE.equals(parts[0])) {
                return activeSessions.contains(parts[1]);
            }
        }
        return false;
    }

    private static void redirectToLogin(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Location", "/");
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private static void serveResource(HttpExchange exchange, String resourcePath, String contentType)
            throws IOException {
        try (InputStream input = DemoBankServer.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                respond(exchange, 500, "text/plain; charset=utf-8", "Demo page resource is missing");
                return;
            }
            byte[] body = input.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(body);
            }
        }
    }

    private void handleTransfer(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            respond(exchange, 405, "application/json; charset=utf-8", "{\"message\":\"Method not allowed\"}");
            return;
        }

        if (!isAuthenticated(exchange)) {
            respond(exchange, 401, "application/json; charset=utf-8",
                    "{\"status\":\"REJECTED\",\"message\":\"Sign in is required.\"}");
            return;
        }

        String formBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> form = parseForm(formBody);
        String beneficiary = form.getOrDefault("beneficiary", "").trim();
        String amountText = form.getOrDefault("amount", "").trim();

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText);
        } catch (NumberFormatException exception) {
            respond(exchange, 422, "application/json; charset=utf-8",
                    "{\"status\":\"REJECTED\",\"message\":\"Enter a valid amount.\"}");
            return;
        }

        if (beneficiary.isBlank() || amount.compareTo(new BigDecimal("0.01")) < 0) {
            respond(exchange, 422, "application/json; charset=utf-8",
                    "{\"status\":\"REJECTED\",\"message\":\"Transfer details are invalid.\"}");
            return;
        }

        lastReference = "TRF-" + nextReference.incrementAndGet();
        successfulTransfers.incrementAndGet();
        String json = "{\"status\":\"SUCCESS\",\"reference\":\"" + lastReference
                + "\",\"amount\":\"" + amountText + "\"}";
        respond(exchange, 201, "application/json; charset=utf-8", json);
    }

    private void handleState(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if ("/api/state/reset".equals(path) && "POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            resetState();
            respond(exchange, 200, "application/json; charset=utf-8", "{\"reset\":true}");
            return;
        }

        if (!"/api/state".equals(path) || !"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            respond(exchange, 404, "application/json; charset=utf-8", "{\"message\":\"Not found\"}");
            return;
        }

        String referenceJson = lastReference == null ? "null" : "\"" + lastReference + "\"";
        String json = "{\"successfulTransfers\":" + successfulTransfers.get()
                + ",\"lastReference\":" + referenceJson + "}";
        respond(exchange, 200, "application/json; charset=utf-8", json);
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> values = new HashMap<>();
        if (body.isBlank()) {
            return values;
        }

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length == 2
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                    : "";
            values.put(key, value);
        }
        return values;
    }

    private static void respond(HttpExchange exchange, int status, String contentType, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
