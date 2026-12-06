package com.hits.personal_agent_harness.configuration.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "llm.gateway")
public record LlmProperties(
        String baseUrl,
        String apiKey,
        Duration timeout
) {}
