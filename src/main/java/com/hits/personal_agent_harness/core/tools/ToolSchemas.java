package com.hits.personal_agent_harness.core.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class ToolSchemas {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private ToolSchemas() {}

    public static JsonNode parse(String json) {
        try {
            return MAPPER.readTree(json);
        } catch (Exception e) {
            throw new IllegalStateException("Invalid internal JSON schema", e);
        }
    }

    public static ToolDefinition readFile() {
        return new ToolDefinition("fs_read_file", "Read a UTF-8 file inside the current workspace.", parse("""
                {"type":"object","properties":{"path":{"type":"string"}},"required":["path"],"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition writeFile() {
        return new ToolDefinition("fs_write_file", "Create or replace a UTF-8 file inside the current workspace.", parse("""
                {"type":"object","properties":{"path":{"type":"string"},"content":{"type":"string"}},"required":["path","content"],"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition listTree() {
        return new ToolDefinition("fs_list_tree", "List files and directories recursively with a maximum depth.", parse("""
                {"type":"object","properties":{"path":{"type":"string"},"depth":{"type":"integer","minimum":1,"maximum":8}},"required":["path"],"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition searchFiles() {
        return new ToolDefinition("fs_search", "Search for a plain-text substring inside workspace files.", parse("""
                {"type":"object","properties":{"query":{"type":"string","minLength":1},"path":{"type":"string"}},"required":["query"],"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition applyPatch() {
        return new ToolDefinition("fs_apply_patch", "Replace one exact text fragment in a workspace file.", parse("""
                {"type":"object","properties":{"path":{"type":"string"},"old_text":{"type":"string"},"new_text":{"type":"string"}},"required":["path","old_text","new_text"],"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition powerShell() {
        return new ToolDefinition("shell_powershell", "Run a PowerShell 7 script inside an isolated Docker sandbox.", parse("""
                {"type":"object","properties":{"script":{"type":"string","minLength":1},"timeout_seconds":{"type":"integer","minimum":1,"maximum":30}},"required":["script"],"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition listSkills() {
        return new ToolDefinition("skill_list", "List available SKILL.md files and their descriptions.", parse("""
                {"type":"object","properties":{},"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition loadSkill() {
        return new ToolDefinition("skill_load", "Load the full instructions for a named skill.", parse("""
                {"type":"object","properties":{"name":{"type":"string"}},"required":["name"],"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition loadInstructions() {
        return new ToolDefinition("workspace_load_instructions", "Load AGENTS.md instructions applicable to a file or directory.", parse("""
                {"type":"object","properties":{"path":{"type":"string"}},"required":["path"],"additionalProperties":false}
                """), true);
    }

    public static ToolDefinition remember() {
        return new ToolDefinition("memory_remember", "Save a durable user or project fact for later conversations.", parse("""
                {"type":"object","properties":{"category":{"type":"string"},"content":{"type":"string"}},"required":["category","content"],"additionalProperties":false}
                """), true);
    }
}
