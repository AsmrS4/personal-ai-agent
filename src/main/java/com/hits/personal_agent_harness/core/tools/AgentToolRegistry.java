package com.hits.personal_agent_harness.core.tools;

import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AgentToolRegistry {
    private final Map<String, AgentTool> tools = new ConcurrentHashMap<>();

    public AgentToolRegistry (List<AgentTool> initialTools) {
        initialTools.forEach(this::register);
    }

    public void register(AgentTool tool) {
        String name = tool.definition().name();
        AgentTool old = tools.putIfAbsent(name, tool);
        if (old != null) {
            throw new IllegalStateException("Duplicate tool name: " + name);
        }
    }

    public AgentTool get(String name) {
        AgentTool tool = tools.get(name);
        if (tool == null) {
            throw new IllegalArgumentException("Unknown tool: " + name);
        }
        return tool;
    }

    public List<ToolDefinition> getDefinitions() {
        return tools.values().stream()
                .map(AgentTool::definition)
                .filter(ToolDefinition::enabled)
                .sorted(java.util.Comparator.comparing(ToolDefinition::name))
                .toList();
    }
}
