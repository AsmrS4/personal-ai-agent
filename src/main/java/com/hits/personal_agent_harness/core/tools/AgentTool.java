package com.hits.personal_agent_harness.core.tools;

import tools.jackson.databind.JsonNode;

import java.util.Map;

public interface AgentTool {
    String toolName();
    String description();
    Map<String, Object> parameters();
    String execute(JsonNode args, ToolContext context);
}
