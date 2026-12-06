package com.hits.personal_agent_harness.core.workspace;

import java.nio.file.Path;
import java.util.UUID;

public interface WorkspaceService {
    Path getRoot(UUID userId, UUID workspaceId);
    UUID getDefaultWorkspaceId(UUID userId);
}
