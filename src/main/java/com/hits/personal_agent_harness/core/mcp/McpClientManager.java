package com.hits.personal_agent_harness.core.mcp;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class McpClientManager {
    private final ObjectMapper mapper;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public McpClientManager(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public JsonNode connect(String serverId, String url, String bearerToken) {
        RestClient.Builder clientBuilder = RestClient.builder().baseUrl(url);
        if (bearerToken != null && !bearerToken.isBlank()) {
            clientBuilder.defaultHeader("Authorization", "Bearer " + bearerToken);
        }
        RestClient client = clientBuilder.build();
        Session session = new Session(client);
        ObjectNode params = mapper.createObjectNode();
        params.put("protocolVersion", "2025-11-25");
        params.set("capabilities", mapper.createObjectNode());
        ObjectNode clientInfo = mapper.createObjectNode();
        clientInfo.put("name", "personal-agent");
        clientInfo.put("version", "1.0.0");
        params.set("clientInfo", clientInfo);
        JsonNode init = request(session, "initialize", params);
        session.initialized = true;
        sessions.put(serverId, session);
        notification(session, "notifications/initialized", mapper.createObjectNode());
        return init;
    }


    public JsonNode request(String serverId, String method, JsonNode params) {
        Session session = sessions.get(serverId);
        if (session == null) throw new IllegalStateException("MCP server is not connected: " + serverId);
        return request(session, method, params);
    }

    private JsonNode request(Session session, String method, JsonNode params) {
        long id = session.ids.incrementAndGet();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("jsonrpc", "2.0");
        body.put("id", id);
        body.put("method", method);
        body.put("params", params);
        HttpResult response = post(session, body);
        if (response.status() < 200 || response.status() >= 300) {
            throw new IllegalStateException("MCP HTTP status " + response.status() + " for " + method);
        }
        if (response.body() == null || response.body().isBlank()) {
            throw new IllegalStateException("MCP server returned an empty JSON response for " + method);
        }
        try {
            JsonNode json = mapper.readTree(extractJson(response.body()));
            if (json.has("error")) {
                throw new IllegalStateException("MCP error: " + json.path("error").toString());
            }
            return json.path("result");
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Invalid MCP JSON response", e);
        }
    }

    private void notification(Session session, String method, JsonNode params) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("jsonrpc", "2.0");
        body.put("method", method);
        body.put("params", params);
        HttpResult response = post(session, body);
        if (response.status() < 200 || response.status() >= 300) {
            throw new IllegalStateException("MCP notification failed with HTTP " + response.status());
        }
    }

    private HttpResult post(Session session, Map<String, Object> body) {
        return session.client.post()
                .uri("")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                .headers(headers -> {
                    if (session.initialized) {
                        headers.set("MCP-Protocol-Version", "2025-11-25");
                    }
                    if (session.sessionId != null) headers.set("Mcp-Session-Id", session.sessionId);
                })
                .body(body)
                .exchange((request, response) -> {
                    String sessionId = response.getHeaders().getFirst("Mcp-Session-Id");
                    if (sessionId != null) session.sessionId = sessionId;
                    String responseBody = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);
                    return new HttpResult(response.getStatusCode().value(), responseBody);
                });
    }

    private String extractJson(String body) {
        String trimmed = body.trim();
        if (trimmed.startsWith("data:")) {
            String data = trimmed.lines()
                    .filter(line -> line.startsWith("data:"))
                    .map(line -> line.substring(5).trim())
                    .reduce((first, second) -> second)
                    .orElse("");
            if (!data.isBlank()) return data;
        }
        if (trimmed.startsWith("event:") || trimmed.startsWith(":")) {
            String data = trimmed.lines()
                    .filter(line -> line.startsWith("data:"))
                    .map(line -> line.substring(5).trim())
                    .reduce((first, second) -> second)
                    .orElse("");
            if (!data.isBlank()) return data;
        }
        return trimmed;
    }

    private static class Session {
        private final RestClient client;
        private final AtomicLong ids = new AtomicLong();
        private volatile String sessionId;
        private volatile boolean initialized;
        private Session(RestClient client) { this.client = client; }
    }

    private record HttpResult(int status, String body) {}
}

