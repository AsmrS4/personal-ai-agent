package com.hits.personal_agent_harness.core.agent;

import com.hits.personal_agent_harness.core.llm.LlmUsage;
import com.hits.personal_agent_harness.core.tools.ToolExecutionResult;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

public record AgentResponse(
        UUID executionId,
        UUID conversationId,
        AgentStatus status,
        String answer,
        LlmUsage usage,
        List<ToolExecutionResult> toolExecutions,
        Duration executionTime
) {
    public static AgentResponse from(AgentState state, Duration duration) {
        return new AgentResponse(
                state.getExecutionId(),
                state.getConversationId(),
                state.getStatus(),
                state.getFinalAnswer(),
                state.getUsage(),
                List.copyOf(state.getToolExecutions()),
                duration
        );
    }
}

