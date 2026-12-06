package com.hits.personal_agent_harness.core.skills;

import com.hits.personal_agent_harness.core.tools.*;
import com.hits.personal_agent_harness.core.workspace.SkillRegistry;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;

@Component
public class ListSkillsTool implements AgentTool {
    private final SkillRegistry registry;

    public ListSkillsTool(SkillRegistry registry) { this.registry = registry; }

    @Override
    public ToolDefinition definition() { return ToolSchemas.listSkills(); }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) throws Exception {
        return ToolResult.success(registry.list(context.workspaceRoot()).toString());
    }
}