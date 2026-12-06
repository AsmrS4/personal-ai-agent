package com.hits.personal_agent_harness.core.sandbox;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sandbox")
public record SandboxProperties(String baseUrl, String token, int maxTimeoutSeconds) {}
