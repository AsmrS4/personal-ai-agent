package com.hits.personal_agent_harness.core.tools.shell;

import com.fasterxml.jackson.databind.JsonNode;
import com.hits.personal_agent_harness.core.sandbox.SandboxClient;
import com.hits.personal_agent_harness.core.sandbox.SandboxRequest;
import com.hits.personal_agent_harness.core.sandbox.SandboxResponse;
import com.hits.personal_agent_harness.core.tools.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PowerShellTool implements AgentTool {
    private final SandboxClient sandbox;
    @Value("${sandbox.max-timeout-seconds:30}")
    private int maxTimeout;

    @Override
    public ToolDefinition definition() { return ToolSchemas.powerShell(); }

    @Override
    public ToolResult execute(ToolContext context, JsonNode arguments) {
        String script = arguments.get("script").asText();
        long timeout = Math.min(maxTimeout,
                Math.max(1, arguments.path("timeout_seconds").asLong(30)));

        SandboxResponse response = sandbox.execute(new SandboxRequest(
                context.executionId(), context.workspaceId(), script, timeout));

        String output = "Exit code: " + response.exitCode()
                + "\nSTDOUT:\n" + response.stdout()
                + "\nSTDERR:\n" + response.stderr();

        if (response.timedOut()) return ToolResult.error("PowerShell timed out\n" + output);
        if (response.exitCode() != 0) return ToolResult.error(output);
        return ToolResult.success(output);
    }
}
