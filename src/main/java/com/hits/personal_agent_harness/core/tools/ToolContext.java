package com.hits.personal_agent_harness.core.tools;

import java.nio.file.Path;
import java.util.UUID;

public record ToolContext(
        UUID executionId,
        UUID userId,
        UUID conversationId,
        UUID workspaceId,
        Path workspaceRoot
) {}

