package com.hits.personal_agent_harness.core.tools;

import tools.jackson.databind.JsonNode;

public record ToolDefinition(
        String name,
        String description,
        JsonNode parameters,
        boolean enabled,
        boolean requiresApproval
) {}