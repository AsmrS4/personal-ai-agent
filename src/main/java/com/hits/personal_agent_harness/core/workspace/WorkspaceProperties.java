package com.hits.personal_agent_harness.core.workspace;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "infra.workspace")
public record WorkspaceProperties(String root, String defaultName) {}
