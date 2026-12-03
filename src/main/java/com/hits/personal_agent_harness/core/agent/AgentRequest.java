package com.hits.personal_agent_harness.core.agent;

import java.util.UUID;

public record AgentRequest(
        UUID userId,
        UUID taskId,
        UUID conversationId,
        UUID workspaceId,
        String message
) {
}
