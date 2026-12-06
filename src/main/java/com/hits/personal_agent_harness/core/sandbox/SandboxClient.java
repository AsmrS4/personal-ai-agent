package com.hits.personal_agent_harness.core.sandbox;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SandboxClient {
    private final RestClient client;

    public SandboxClient(RestClient.Builder builder, SandboxProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(java.time.Duration.ofSeconds(5));
        factory.setReadTimeout(java.time.Duration.ofSeconds(properties.maxTimeoutSeconds() + 15L));
        this.client = builder.baseUrl(properties.baseUrl())
                .requestFactory(factory)
                .defaultHeader("Authorization", "Bearer " + properties.token())
                .build();
    }

    public SandboxResponse execute(SandboxRequest request) {
        SandboxResponse response = client.post()
                .uri("/internal/sandbox/execute")
                .body(request)
                .retrieve()
                .body(SandboxResponse.class);
        if (response == null) throw new IllegalStateException("Sandbox returned an empty response");
        return response;
    }
}

