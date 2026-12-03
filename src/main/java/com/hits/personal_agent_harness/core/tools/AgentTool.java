package com.hits.personal_agent_harness.core.tools;

import tools.jackson.databind.JsonNode;

public interface AgentTool {
    String toolName();
    String description();
    JsonNode parameters();
    String execute(JsonNode args, ToolContext context);
}
