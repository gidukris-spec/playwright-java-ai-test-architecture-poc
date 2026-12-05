package com.example.poc.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import graphql.ExecutionInput;
import graphql.GraphQL;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/** Minimal GraphQL endpoint for the demo app, backed by the WireMock OTP dependency. */
public final class OtpGraphqlService {
    private static final String SCHEMA = """
            type Query {
              health: String!
            }

            type Mutation {
              verifyOtp(input: OtpVerificationInput!): OtpVerification!
            }

            input OtpVerificationInput {
              customerId: ID!
              code: String!
            }

            type OtpVerification {
              valid: Boolean!
              message: String!
              destinationLabel: String!
            }
            """;

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() { };

    private final String otpServiceBaseUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();
    private final GraphQL graphQL;

    public OtpGraphqlService(String otpServiceBaseUrl) {
        this.otpServiceBaseUrl = otpServiceBaseUrl.endsWith("/")
                ? otpServiceBaseUrl.substring(0, otpServiceBaseUrl.length() - 1)
                : otpServiceBaseUrl;

        TypeDefinitionRegistry typeRegistry = new SchemaParser().parse(SCHEMA);
        RuntimeWiring wiring = RuntimeWiring.newRuntimeWiring()
                .type("Query", type -> type.dataFetcher("health", environment -> "ready"))
                .type("Mutation", type -> type.dataFetcher("verifyOtp", environment ->
                        verifyOtp(environment.getArgument("input"))))
                .build();
        this.graphQL = GraphQL.newGraphQL(
                new SchemaGenerator().makeExecutableSchema(typeRegistry, wiring)).build();
    }

    public String execute(String requestBody) throws IOException {
        Map<String, Object> payload = objectMapper.readValue(requestBody, MAP_TYPE);
        Object query = payload.get("query");
        if (!(query instanceof String queryText) || queryText.isBlank()) {
            return objectMapper.writeValueAsString(Map.of(
                    "errors", new Object[]{Map.of("message", "GraphQL request must contain a query.")}));
        }

        Object rawVariables = payload.getOrDefault("variables", Map.of());
        if (!(rawVariables instanceof Map<?, ?>)) {
            return objectMapper.writeValueAsString(Map.of(
                    "errors", new Object[]{Map.of("message", "GraphQL variables must be an object.")}));
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> variables = (Map<String, Object>) rawVariables;
        ExecutionInput input = ExecutionInput.newExecutionInput()
                .query(queryText)
                .variables(variables)
                .build();
        return objectMapper.writeValueAsString(graphQL.execute(input).toSpecification());
    }

    private Map<String, Object> verifyOtp(Map<String, Object> input) throws IOException, InterruptedException {
        Map<String, Object> mockRequestBody = Map.of(
                "customerId", input.get("customerId"),
                "code", input.get("code"));
        HttpRequest request = HttpRequest.newBuilder(URI.create(otpServiceBaseUrl + "/otp/verify"))
                .timeout(Duration.ofSeconds(3))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(mockRequestBody)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("OTP mock returned HTTP " + response.statusCode());
        }
        return objectMapper.readValue(response.body(), MAP_TYPE);
    }
}
