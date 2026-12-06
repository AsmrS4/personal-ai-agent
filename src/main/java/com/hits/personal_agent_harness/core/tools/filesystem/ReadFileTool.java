package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.*;
import com.hits.personal_agent_harness.core.workspace.AgentsMdLoader;
import com.hits.personal_agent_harness.core.workspace.PathSecurityValidator;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ReadFileTool implements AgentTool {
    private static final long MAX_FILE_BYTES = 100_000;
    private final PathSecurityValidator validator;
    private final AgentsMdLoader agentsLoader;

    public ReadFileTool(PathSecurityValidator validator, AgentsMdLoader agentsLoader) {
        this.validator = validator;
        this.agentsLoader = agentsLoader;
    }

    @Override
    public ToolDefinition definition() { return ToolSchemas.readFile(); }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) throws Exception {
        Path file = validator.resolveExisting(
                context.workspaceRoot(), arguments.get("path").asText());
        if (!Files.isRegularFile(file)) return ToolResult.error("Path is not a regular file");
        if (Files.size(file) > MAX_FILE_BYTES) return ToolResult.error("File exceeds 100 KB read limit");
        String content = Files.readString(file);
        var instructions = agentsLoader.loadFor(context.workspaceRoot(), file);
        String prefix = instructions.isEmpty() ? ""
                : "Applicable AGENTS.md instructions (follow within system safety rules):\n"
                + String.join("\n\n", instructions) + "\n\n--- FILE CONTENT ---\n";
        return ToolResult.success(prefix + content);
    }
}

