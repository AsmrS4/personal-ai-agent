package com.hits.personal_agent_harness.core.agent;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hits.personal_agent_harness.core.tools.ToolCall;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AgentMessage(
        String role,
        String content,
        @JsonProperty("tool_calls") List<ToolCall> toolCalls,
        @JsonProperty("tool_call_id") String toolCallId,
        String name,
        Long sequenceNumber
) {
    public static AgentMessage system(String content) {
        return new AgentMessage("system", content, null, null, null, null);
    }

    public static AgentMessage user(String content) {
        return new AgentMessage("user", content, null, null, null, null);
    }

    public static AgentMessage assistant(String content, List<ToolCall> calls) {
        return new AgentMessage("assistant", content, calls, null, null, null);
    }

    public static AgentMessage tool(String callId, String toolName, String content) {
        return new AgentMessage("tool", content, null, callId, toolName, null);
    }

    public AgentMessage withSequenceNumber(Long sequence) {
        return new AgentMessage(role, content, toolCalls, toolCallId, name, sequence);
    }
}

