package com.hits.personal_agent_harness.core.tools;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ToolCall(

        String id,

        String type,

        @JsonProperty("function")
        FunctionCall function

) {

    public record FunctionCall(

            String name,

            String arguments

    ) {}
}