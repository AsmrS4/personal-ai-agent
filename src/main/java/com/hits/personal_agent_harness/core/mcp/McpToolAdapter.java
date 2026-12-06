package com.hits.personal_agent_harness.core.mcp;

import com.fasterxml.jackson.core.type.TypeReference;
import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;
import com.hits.personal_agent_harness.core.tools.ToolDefinition;
import com.hits.personal_agent_harness.core.tools.ToolResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class McpToolAdapter implements AgentTool {
    private final McpClientManager manager;
    private final ObjectMapper mapper;
    private final String serverId;
    private final String remoteName;
    private final ToolDefinition definition;

    public McpToolAdapter(McpClientManager manager,
                          ObjectMapper mapper,
                          String serverId,
                          String remoteName,
                          ToolDefinition definition) {
        this.manager = manager;
        this.mapper = mapper;
        this.serverId = serverId;
        this.remoteName = remoteName;
        this.definition = definition;
    }

    @Override
    public ToolDefinition definition() { return definition; }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) throws Exception {
        Map<String, Object> args = mapper.convertValue(arguments, new TypeReference<>() {});
        JsonNode params = mapper.createObjectNode()
                .put("name", remoteName)
                .set("arguments", mapper.valueToTree(args));
        JsonNode result = manager.request(serverId, "tools/call", params);
        if (result.path("isError").asBoolean(false)) {
            return ToolResult.error(result.path("content").toString());
        }
        return ToolResult.success(result.path("content").toString());
    }
}
