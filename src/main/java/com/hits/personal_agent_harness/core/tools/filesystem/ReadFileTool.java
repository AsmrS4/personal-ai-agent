package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;

public class ReadFileTool implements AgentTool {
    @Override
    public String toolName() {
        return "fs.read_file";
    }

    @Override
    public String description() {
        return "Прочитать текстовый файл";
    }

    @Override
    public String execute(Object args, ToolContext context) {
        return "";
    }
}
