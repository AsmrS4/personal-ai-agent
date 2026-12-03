package com.hits.personal_agent_harness.core.llm;

import com.hits.personal_agent_harness.configuration.llm.LlmProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class LiteLlmClient implements LlmGatewayClient{
    private final RestClient restClient;
    private final LlmProperties properties;

    @Override
    public LlmResponse complete(LlmRequest request) {
        return null;
    }
}
