package com.hits.personal_agent_harness.core.agent;

import java.util.List;
import java.util.UUID;

public record AgentRequest(
        UUID executionId,
        UUID userId,
        UUID conversationId,
        UUID workspaceId,
        String message,
        String modelAlias,
        String contextSummary,
        List<AgentMessage> history
) {}

