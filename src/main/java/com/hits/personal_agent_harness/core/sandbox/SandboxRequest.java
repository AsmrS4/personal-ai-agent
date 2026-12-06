package com.hits.personal_agent_harness.core.sandbox;


import java.util.UUID;

public record SandboxRequest(
        UUID executionId,
        UUID workspaceId,
        String script,
        long timeoutSeconds
) {}
