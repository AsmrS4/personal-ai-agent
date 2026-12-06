package com.hits.personal_agent_harness.core.tools;

import com.hits.personal_agent_harness.core.agent.AgentMessage;

import java.time.Duration;

public record ToolExecutionResult(
        String toolCallId,
        String toolName,
        boolean success,
        String output,
        Duration duration
) {
    public AgentMessage toMessage() {
        String result = success ? output : "Tool error: " + output;
        return AgentMessage.tool(toolCallId, toolName, result);
    }
}
