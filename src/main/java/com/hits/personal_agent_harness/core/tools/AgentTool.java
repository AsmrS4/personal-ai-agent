package com.hits.personal_agent_harness.core.tools;

import tools.jackson.databind.JsonNode;

import java.util.Map;

public interface AgentTool {
    ToolDefinition definition();
    ToolResult execute(ToolContext context, JsonNode arguments) throws Exception;
}
