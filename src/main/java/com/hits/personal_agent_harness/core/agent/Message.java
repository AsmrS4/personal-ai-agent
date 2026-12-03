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
}
