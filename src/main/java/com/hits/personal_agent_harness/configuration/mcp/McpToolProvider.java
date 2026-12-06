package com.hits.personal_agent_harness.configuration.mcp;

import com.hits.personal_agent_harness.core.mcp.McpClientManager;
import com.hits.personal_agent_harness.core.mcp.McpToolAdapter;
import com.hits.personal_agent_harness.core.tools.AgentToolRegistry;
import com.hits.personal_agent_harness.core.tools.ToolDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class McpToolProvider {
    private static final Logger log = LoggerFactory.getLogger(McpToolProvider.class);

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
