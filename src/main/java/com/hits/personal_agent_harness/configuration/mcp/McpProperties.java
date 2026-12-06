package com.hits.personal_agent_harness.configuration.mcp;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "mcp")
public record McpProperties(List<Server> servers) {
    public record Server(String id, boolean enabled, String url, String bearerToken) {}
    public McpProperties {
        servers = servers == null ? List.of() : List.copyOf(servers);
    }
}
