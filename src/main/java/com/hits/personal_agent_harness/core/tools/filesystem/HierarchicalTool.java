package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.*;
import com.hits.personal_agent_harness.core.workspace.DirectoryTreeReader;
import com.hits.personal_agent_harness.core.workspace.PathSecurityValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class HierarchicalTool implements AgentTool {
    private final PathSecurityValidator validator;
    private final DirectoryTreeReader reader;

    @Override
    public ToolDefinition definition() { return ToolSchemas.listTree(); }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) throws Exception {
        String path = arguments.path("path").asText(".");
        int depth = Math.max(1, Math.min(arguments.path("depth").asInt(3), 8));
        var directory = validator.resolveExisting(context.workspaceRoot(), path);
        if (!java.nio.file.Files.isDirectory(directory)) {
            return ToolResult.error("Path is not a directory");
        }
        return ToolResult.success(String.join("\n", reader.read(directory, depth, 500)));
    }
}
