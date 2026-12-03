package com.hits.personal_agent_harness.core.llm;

public interface LlmGatewayClient {
    LlmResponse complete(LlmRequest request);
}
