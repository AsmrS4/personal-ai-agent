package com.hits.personal_agent_harness.core.tools;

import org.springframework.stereotype.Service;

@Service
public class ToolPermissionService {
    public void check(ToolDefinition definition, ToolContext context) {
        if (definition == null || !definition.enabled()) {
            throw new SecurityException("Tool is disabled");
        }
        if (context == null || context.userId() == null || context.workspaceId() == null) {
            throw new SecurityException("Missing user or workspace context");
        }
        if (definition.name().startsWith("shell_") && context.workspaceRoot() == null) {
            throw new SecurityException("Shell execution requires a workspace");
        }
    }
}
