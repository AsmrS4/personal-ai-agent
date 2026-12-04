package com.hits.personal_agent_harness.core.llm;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hits.personal_agent_harness.core.agent.Message;
import com.hits.personal_agent_harness.core.tools.ToolDefinition;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record LlmRequest(
        String model,
        List<Message> messages,
        List<ToolDefinition> tools,
        @JsonProperty("tool_choice")
        String toolChoice,
        @JsonProperty("max_tokens")
        Integer maxTokens,
        UUID userId,
        UUID taskId,
        Map<String, Object> metadata
) {
}
