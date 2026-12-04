package com.hits.personal_agent_harness.core.tools;

import com.hits.personal_agent_harness.harness.channel.ChannelKind;

import java.nio.file.Path;
import java.util.UUID;

public record ToolContext (
        UUID userId,
        UUID conversationId,
        UUID taskId,
        UUID workspaceId,
        Path workspaceRoot,
        ChannelKind channel
) {}
