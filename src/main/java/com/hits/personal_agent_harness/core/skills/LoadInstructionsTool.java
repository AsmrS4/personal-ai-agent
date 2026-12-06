package com.hits.personal_agent_harness.core.skills;

import com.hits.personal_agent_harness.core.tools.*;
import com.hits.personal_agent_harness.core.workspace.AgentsMdLoader;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;

@Component
public class LoadInstructionsTool implements AgentTool {
    private final AgentsMdLoader loader;

    public LoadInstructionsTool(AgentsMdLoader loader) { this.loader = loader; }

    @Override
    public ToolDefinition definition() { return ToolSchemas.loadInstructions(); }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) throws Exception {
        var instructions = loader.loadFor(
                context.workspaceRoot(),
                context.workspaceRoot().resolve(arguments.get("path").asText(".")));
        return ToolResult.success(instructions.isEmpty()
                ? "No AGENTS.md instructions found."
                : String.join("\n\n", instructions));
    }
}
