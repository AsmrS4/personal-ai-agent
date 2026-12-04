package com.hits.personal_agent_harness.core.agent;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hits.personal_agent_harness.core.tools.ToolCall;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Message(
    MessageRole role,
    String content,
    @JsonProperty("tool_calls")
    List<ToolCall> toolCalls,
    @JsonProperty("tool_call_id")
    String toolCallId,
    String name
) {
    public static Message system(String content) {
        return new Message(
                MessageRole.SYSTEM,
                content,
                null,
                null,
                null
        );
    }

    public static Message user(String content) {
        return new Message(
                MessageRole.USER,
                content,
                null,
                null,
                null
        );
    }

    public static Message assistant(String content, List<ToolCall> toolCalls) {
        return new Message(
                MessageRole.ASSISTANT,
                content,
                toolCalls,
                null,
                null
        );
    }

    public static Message tool(
            String toolCallId,
            String toolName,
            String content
    ) {
        return new Message(
                MessageRole.TOOL,
                content,
                null,
                toolCallId,
                toolName
        );
    }
}
