package com.hits.personal_agent_harness.core.conversation;

import java.util.UUID;

public record Conversation(UUID id, UUID userId, UUID workspaceId, String title) {}
