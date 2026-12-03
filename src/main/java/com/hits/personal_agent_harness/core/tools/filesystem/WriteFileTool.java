package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;
import com.hits.personal_agent_harness.core.workspace.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class WriteFileTool implements AgentTool {
    private final WorkspaceService workspaceService;

    @Override
    public String toolName() {
        return "fs.write_file";
    }

    @Override
    public String description() {
        return "Создать файл или директорию";
    }

    @Override
    public JsonNode parameters() {
        return null;
    }

    @Override
    public String execute(JsonNode args, ToolContext context) {
        workspaceService.writeFile();
        return "Файл успешно создан.";
    }
}
