package com.hits.personal_agent_harness.configuration.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hits.personal_agent_harness.core.mcp.McpClientManager;
import com.hits.personal_agent_harness.core.mcp.McpToolAdapter;
import com.hits.personal_agent_harness.core.tools.AgentToolRegistry;
import com.hits.personal_agent_harness.core.tools.ToolDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
@EnableConfigurationProperties({McpProperties.class})
public class McpToolProvider {

    @Bean
    ApplicationRunner registerMcpTools(McpProperties properties,
                                       McpClientManager manager,
                                       AgentToolRegistry registry,
                                       ObjectMapper mapper) {
        return args -> {
            for (McpProperties.Server server : properties.servers()) {
                if (!server.enabled()) continue;
                try {
                    manager.connect(server.id(), server.url(), server.bearerToken());
                    JsonNode result = manager.request(
                            server.id(), "tools/list", mapper.createObjectNode());
                    for (JsonNode tool : result.path("tools")) {
                        String remoteName = tool.path("name").asText();
                        String publicName = "mcp_" + server.id().replaceAll("[^A-Za-z0-9_-]", "_")
                                + "_" + remoteName.replaceAll("[^A-Za-z0-9_-]", "_");
                        JsonNode schema = tool.path("inputSchema");
                        if (schema.isMissingNode() || schema.isNull()) {
                            schema = mapper.readTree("{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}");
                        }
                        ToolDefinition definition = new ToolDefinition(
                                publicName,
                                tool.path("description").asText("MCP tool " + remoteName),
                                schema,
                                true
                        );
                        registry.register(new McpToolAdapter(
                                manager, mapper, server.id(), remoteName, definition));
                    }
                    log.info("Registered MCP tools from server {}", server.id());
                } catch (Exception e) {
                    log.warn("MCP server {} was not connected: {}", server.id(), e.getMessage());
                }
            }
        };
    }
}
