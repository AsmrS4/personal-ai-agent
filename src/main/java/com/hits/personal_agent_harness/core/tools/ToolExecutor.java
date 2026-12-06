package com.hits.personal_agent_harness.core.tools;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ToolExecutor {
    private final AgentToolRegistry registry;
    private final ToolArgumentValidator validator;
    private final ToolPermissionService permissions;
    private final ObjectMapper mapper;


    public ToolExecutionResult execute(ToolCall call, ToolContext context, int maxOutputChars) {
        Instant started = Instant.now();
        String name = call.function() == null ? "unknown" : call.function().name();
        try {
            if (call.function() == null || call.function().arguments() == null) {
                throw new IllegalArgumentException("Malformed tool call");
            }
            AgentTool tool = registry.get(name);
            ToolDefinition definition = tool.definition();
            JsonNode arguments = mapper.readTree(call.function().arguments());
            validator.validate(arguments, definition.parameters());
            permissions.check(definition, context);
            ToolResult result = tool.execute(context, arguments);
            String output = result.content() == null ? "" : result.content();
            if (output.length() > maxOutputChars) {
                output = output.substring(0, maxOutputChars) + "\n[Output truncated]";
            }
            return new ToolExecutionResult(call.id(), name, result.success(), output,
                    Duration.between(started, Instant.now()));
        } catch (Exception e) {
            String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            return new ToolExecutionResult(call.id(), name, false,
                    "Tool execution error: " + message,
                    Duration.between(started, Instant.now()));
        }
    }
}
