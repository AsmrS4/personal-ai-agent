package com.hits.personal_agent_harness.core.tools;

import com.hits.personal_agent_harness.core.agent.Message;

public record ToolExecutionResult(
        String toolCallId,
        String toolName,
        boolean success,
        String output
) {

    public Message toMessage() {
        return Message.tool(
                toolCallId,
                toolName,
                output
        );
    }
}
