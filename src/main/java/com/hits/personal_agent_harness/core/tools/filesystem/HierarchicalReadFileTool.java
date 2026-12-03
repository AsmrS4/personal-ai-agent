package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;

public class HierarchicalReadFileTool implements AgentTool {
    @Override
    public String toolName() {
        return "fs.list_files";
    }

    @Override
    public String description() {
        return "Получить иерархическую структуру каталога";
    }

    @Override
    public String execute(Object args, ToolContext context) {
        return "";
    }
}
