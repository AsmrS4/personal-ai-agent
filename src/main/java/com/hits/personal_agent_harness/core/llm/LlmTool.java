package com.hits.personal_agent_harness.core.llm;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public record LlmTool(
        String type,
        @JsonProperty("function")
        FunctionDefinition function

) {
    public static LlmTool from(
            String name,
            String description,
            Map<String, Object> parameters
    ) {
        return new LlmTool(
                "function",
                new FunctionDefinition(
                        name,
                        description,
                        parameters
                )
        );
    }

    public record FunctionDefinition(
            String name,
            String description,
            Map<String, Object> parameters
    ) {}
}
