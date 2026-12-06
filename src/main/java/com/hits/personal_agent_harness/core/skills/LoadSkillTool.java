package com.hits.personal_agent_harness.core.skills;

import com.hits.personal_agent_harness.core.tools.*;
import com.hits.personal_agent_harness.core.workspace.SkillRegistry;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;

@Component
public class LoadSkillTool implements AgentTool {
    private final SkillRegistry registry;

    public LoadSkillTool(SkillRegistry registry) { this.registry = registry; }

    @Override
    public ToolDefinition definition() { return ToolSchemas.loadSkill(); }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) throws Exception {
        return ToolResult.success(registry.load(
                context.workspaceRoot(), arguments.get("name").asText()));
    }
}
