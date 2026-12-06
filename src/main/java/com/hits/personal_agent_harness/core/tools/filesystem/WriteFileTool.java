package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.*;
import com.hits.personal_agent_harness.core.workspace.PathSecurityValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.nio.file.*;

//TODO:строка 25(переписать)
@Component
@RequiredArgsConstructor
public class WriteFileTool implements AgentTool {
    private final PathSecurityValidator validator;

    @Override
    public ToolDefinition definition() { return ToolSchemas.writeFile(); }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) throws Exception {
        Path target = validator.resolveForWrite(
                context.workspaceRoot(), arguments.get("path").asText());
        String content = arguments.get("content").asText();
        Path temporary = Files.createTempFile(target.getParent(), ".personal-agent-", ".tmp");
        try {
            Files.writeString(temporary, content, StandardOpenOption.TRUNCATE_EXISTING);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
        return ToolResult.success("File saved: " + context.workspaceRoot().relativize(target));
    }
}
