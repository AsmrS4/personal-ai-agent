package com.hits.personal_agent_harness.configuration.agent;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "agent")
public record AgentProperties(
        String defaultModel,
        int maxIterations,
        int maxToolCalls,
        int maxOutputTokens,
        int maxContextTokens,
        double contextThreshold,
        Duration maxExecutionDuration,
        int maxToolOutputChars,
        String systemPrompt
) {}