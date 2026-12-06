package com.hits.personal_agent_harness.core.tools;


import com.fasterxml.jackson.databind.JsonNode;

public interface AgentTool {
    ToolDefinition definition();
    ToolResult execute(ToolContext context, JsonNode arguments) throws Exception;
}
