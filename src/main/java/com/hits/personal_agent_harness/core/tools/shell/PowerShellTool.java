package com.hits.personal_agent_harness.core.tools.shell;

import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;

public class PowerShellTool implements AgentTool {
    @Override
    public String toolName() {
        return "shell.powershell";
    }

    @Override
    public String description() {
        return "Выполнить PowerShell скрипт в отдельном sandbox-контейнере";
    }

    @Override
    public String execute(Object args, ToolContext context) {
        return "";
    }
}
