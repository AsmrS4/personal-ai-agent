package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;
import com.hits.personal_agent_harness.core.workspace.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ReadFileTool implements AgentTool {
    private final WorkspaceService workspaceService;

    @Override
    public String toolName() {
        return "fs.read_file";
    }

    @Override
    public String description() {
        return "Прочитать текстовый файл";
    }

    @Override
    public Map<String, Object> parameters() {
        return null;
    }

    @Override
    public String execute(JsonNode args, ToolContext context) {
        return workspaceService.readFile();
    }
}
