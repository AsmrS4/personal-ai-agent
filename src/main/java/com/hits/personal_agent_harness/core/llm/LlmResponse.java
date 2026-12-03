package com.hits.personal_agent_harness.core.llm;

import com.hits.personal_agent_harness.core.agent.Message;

public record LlmResponse(
        String responseId,
        String model,
        Message message,
        String finishReason,
        LlmUsage usage
) {}
