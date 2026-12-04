package com.hits.personal_agent_harness.configuration.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "llm.gateway")
public record LlmProperties(
        String baseUrl,
        String apiKey
) {}
