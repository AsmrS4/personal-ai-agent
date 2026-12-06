package com.hits.personal_agent_harness.core.sandbox;

public record SandboxResponse(
        int exitCode,
        String stdout,
        String stderr,
        boolean timedOut,
        long executionTimeMs
) {}
