package com.hits.personal_agent_harness.core.tools;

public interface AgentTool {
    String toolName();
    String description();
    String execute(Object args, ToolContext context);
}
