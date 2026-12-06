package com.hits.personal_agent_harness.core.memory;


import com.fasterxml.jackson.databind.JsonNode;
import com.hits.personal_agent_harness.core.tools.*;
import org.springframework.stereotype.Component;

@Component
public class RememberTool implements AgentTool {
    private final MemoryService memory;

    public RememberTool(MemoryService memory) { this.memory = memory; }

    @Override
    public ToolDefinition definition() { return ToolSchemas.remember(); }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) {
        String category = arguments.get("category").asText();
        String content = arguments.get("content").asText();
        memory.remember(context.userId(), context.workspaceId(), category, content);
        return ToolResult.success("Memory saved");
    }
}