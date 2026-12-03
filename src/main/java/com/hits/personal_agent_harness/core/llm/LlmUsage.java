package com.hits.personal_agent_harness.core.llm;

import java.math.BigDecimal;

public record LlmUsage(
        long promptTokens,
        long completionTokens,
        long totalTokens,
        BigDecimal estimatedCost
) {

    public static LlmUsage empty() {
        return new LlmUsage(
                0,
                0,
                0,
                BigDecimal.ZERO
        );
    }
}