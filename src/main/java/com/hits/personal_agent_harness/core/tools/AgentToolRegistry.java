package com.hits.personal_agent_harness.core.tools;

import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@Component
public class AgentToolRegistry {
    private final Map<String, AgentTool> tools;

    public AgentToolRegistry() {
        this.tools = new HashMap<>();
    }

    public String execute(String toolName, JsonNode args, ToolContext context) {
        AgentTool tool = findTool(toolName);
        return tool.execute(args, context);
    }

    public void addAgentTool(AgentTool agentTool) {
        this.tools.put(agentTool.toolName(), agentTool);
    }

    public AgentTool getAgentTool(String toolName) {
        return findTool(toolName);
    }

    private AgentTool findTool(String toolName) {
        AgentTool tool = tools.get(toolName);
        if(tool == null) throw new NoSuchElementException("Unknown tool: " + toolName);

        return tool;
    }
}
