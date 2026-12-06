package com.hits.personal_agent_harness.core.llm;

import com.hits.personal_agent_harness.core.agent.AgentMessage;

public record LlmResponse(
        String responseId,
        String model,
        AgentMessage message,
        String finishReason,
        LlmUsage usage
) {}
