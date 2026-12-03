package com.hits.personal_agent_harness.configuration.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "llm.gateway")
public class LlmProperties {
    private String baseUrl;
    private String apiKey;
}
