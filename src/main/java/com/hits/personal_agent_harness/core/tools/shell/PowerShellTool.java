package com.hits.personal_agent_harness.core.tools.shell;

import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;
import com.hits.personal_agent_harness.core.workspace.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PowerShellTool implements AgentTool {
    private final WorkspaceService workspaceService;

    @Override
    public String toolName() {
        return "shell.powershell_run";
    }

    @Override
    public String description() {
        return "Выполнить PowerShell скрипт в отдельном sandbox-контейнере";
    }

    @Override
    public Map<String, Object> parameters() {
        return null;
    }

    @Override
    public String execute(JsonNode args, ToolContext context) {
        return "";
    }
}
