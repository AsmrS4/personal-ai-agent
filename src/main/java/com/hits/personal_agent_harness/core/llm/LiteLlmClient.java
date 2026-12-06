package com.hits.personal_agent_harness.core.llm;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hits.personal_agent_harness.configuration.llm.LlmPricingProperties;
import com.hits.personal_agent_harness.configuration.llm.LlmProperties;
import com.hits.personal_agent_harness.core.agent.AgentMessage;
import com.hits.personal_agent_harness.core.tools.ToolCall;
import com.hits.personal_agent_harness.core.tools.ToolDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class LiteLlmClient implements LlmGatewayClient {
    private final RestClient client;
    private final LlmPricingProperties pricing;

    public LiteLlmClient(
            @Qualifier("liteLlmRestClient") RestClient client,
            LlmProperties properties,
            LlmPricingProperties pricing
    ) {
        this.pricing = pricing;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(java.time.Duration.ofSeconds(20));
        factory.setReadTimeout(properties.timeout() == null
                ? java.time.Duration.ofSeconds(120) : properties.timeout());

        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new IllegalStateException("API key for LiteLLM is not configured!");
        }

        this.client = client;
    }

    @Override
    public LlmResponse complete(LlmRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", request.model());
        body.put("messages", request.messages().stream().map(this::mapMessage).toList());
        body.put("max_tokens", request.maxTokens());
        body.put("temperature", 0.2);

        List<Map<String, Object>> tools = request.tools() == null
                ? List.of()
                : request.tools().stream()
                .filter(ToolDefinition::enabled)
                .map(this::mapTool)
                .toList();

        if (!tools.isEmpty()) {
            body.put("tools", tools);
            body.put("tool_choice", request.toolChoice() == null ? "auto" : request.toolChoice());
        }

        if (request.userId() != null) {
            body.put("user", request.userId().toString());
        }

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("application", "personal-agent");
        if (request.executionId() != null) {
            metadata.put("execution_id", request.executionId().toString());
        }
        body.put("metadata", metadata);
        ChatResponse response;
        try {
            response = client.post()
                    .uri("/v1/chat/completions")
                    .body(body)
                    .retrieve()
                    .body(ChatResponse.class);
        } catch (Exception e) {
            log.info("Failed process message with: {}", e.getMessage());
            throw new RuntimeException(e);
        }

        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new IllegalStateException("LiteLLM returned an empty chat completion");
        }

        ChatChoice choice = response.choices().getFirst();
        ChatMessage message = choice.message();
        if (message == null) {
            throw new IllegalStateException("LiteLLM response has no message");
        }

        AgentMessage assistant = AgentMessage.assistant(
                message.content(), message.toolCalls());

        ChatUsage usage = response.usage();
        LlmUsage mappedUsage = usage == null
                ? LlmUsage.empty()
                : new LlmUsage(usage.promptTokens(), usage.completionTokens(),
                usage.totalTokens(), pricing.estimate(request.model(),
                usage.promptTokens(), usage.completionTokens()));

        return new LlmResponse(response.id(), response.model(), assistant,
                choice.finishReason(), mappedUsage);
    }

    private Map<String, Object> mapMessage(AgentMessage message) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("role", message.role());
        if (message.content() != null) result.put("content", message.content());
        if (message.toolCalls() != null && !message.toolCalls().isEmpty()) {
            result.put("tool_calls", message.toolCalls());
        }
        if (message.toolCallId() != null) result.put("tool_call_id", message.toolCallId());
        if (message.name() != null) result.put("name", message.name());
        return result;
    }

    private Map<String, Object> mapTool(ToolDefinition definition) {
        return Map.of("type", "function", "function", Map.of(
                "name", definition.name(),
                "description", definition.description(),
                "parameters", definition.parameters()));
    }

    public record ChatResponse(
            String id,
            String model,
            List<ChatChoice> choices,
            ChatUsage usage
    ) {}

    public record ChatChoice(
            ChatMessage message,
            @JsonProperty("finish_reason") String finishReason
    ) {}

    public record ChatMessage(
            String role,
            String content,
            @JsonProperty("tool_calls") List<ToolCall> toolCalls
    ) {}

    public record ChatUsage(
            @JsonProperty("prompt_tokens") long promptTokens,
            @JsonProperty("completion_tokens") long completionTokens,
            @JsonProperty("total_tokens") long totalTokens
    ) {}
}