package com.hits.personal_agent_harness.core.llm;

import com.hits.personal_agent_harness.core.agent.AgentMessage;
import com.hits.personal_agent_harness.core.tools.ToolDefinition;

import java.util.List;
import java.util.UUID;

public record LlmRequest(
        String model,
        List<AgentMessage> messages,
        List<ToolDefinition> tools,
        String toolChoice,
        Integer maxTokens,
        UUID userId,
        UUID executionId
) {}
