package com.hits.personal_agent_harness.core.tools;

public record ToolResult(
        boolean success,
        String content
)
{
    public static ToolResult success(String text) {
        return new ToolResult(true, text);
    }

    public static ToolResult error(String text) {
        return new ToolResult(false, text);
    }
}
