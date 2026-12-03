package com.hits.personal_agent_harness.core.tools.filesystem;

import com.hits.personal_agent_harness.core.tools.AgentTool;
import com.hits.personal_agent_harness.core.tools.ToolContext;

public class EditFileTool implements AgentTool {
    @Override
    public String toolName() {
        return "fs.edit_file";
    }

    @Override
    public String description() {
        return "Редактировать файл";
    }

    @Override
    public String execute(Object args, ToolContext context) {
        return "";
    }
}
