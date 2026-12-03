package com.hits.personal_agent_harness.core.llm;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hits.personal_agent_harness.core.agent.Message;

import java.util.List;

public record LlmRequest(
        String model,
        List<Message> messages,
        List<LlmTool> tools,
        @JsonProperty("tool_choice")
        String toolChoice,
        @JsonProperty("max_tokens")
        Integer maxTokens
) {
}
