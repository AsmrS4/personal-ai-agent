package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;

public class WriteFileTool implements AgentTool {
    @Override
    public String toolName() {
        return "fs.write_file";
    }

    @Override
    public String description() {
        return "Создать файл или директорию";
    }

    @Override
    public String execute(Object args, ToolContext context) {
        return "";
    }
}
