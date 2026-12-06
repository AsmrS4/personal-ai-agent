package com.hits.personal_agent_harness.configuration.sandbox;

import com.hits.personal_agent_harness.core.sandbox.SandboxProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SandboxProperties.class)
public class SandboxConfig { }
