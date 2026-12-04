package com.hits.personal_agent_harness.core.llm;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hits.personal_agent_harness.configuration.llm.LlmProperties;
import com.hits.personal_agent_harness.core.agent.Message;
import com.hits.personal_agent_harness.core.tools.ToolCall;
import com.hits.personal_agent_harness.core.tools.ToolDefinition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class LiteLlmClient implements LlmGatewayClient {

    private final RestClient client;
    private final LlmProperties properties;
    private final ObjectMapper mapper;

    private final String EMPTY_RESULT = "Получен пустой ответ от LLM";

    public LiteLlmClient(
            RestClient.Builder builder,
            LlmProperties properties,
            ObjectMapper mapper
    ) {
        this.properties = properties;
        this.mapper = mapper;

        this.client = builder
                .baseUrl(properties.baseUrl())
                .defaultHeader(
                        "Authorization",
                        "Bearer " + properties.apiKey()
                )
                .build();
    }

    @Override
    public LlmResponse complete(LlmRequest request) {

        List<Map<String, Object>> messages =
                request.messages().stream()
                        .map(this::mapMessage)
                        .toList();

        List<Map<String, Object>> tools =
                request.tools().stream()
                        .filter(ToolDefinition::enabled)
                        .map(this::mapTool)
                        .toList();

        ChatRequest body = new ChatRequest(
                request.model(),
                messages,
                tools,
                request.toolChoice(),
                request.maxTokens(),
                request.userId().toString(),
                Map.of(
                        "task_id",
                        request.taskId().toString()
                )
        );

        ChatResponse response = client.post()
                .uri("/v1/chat/completions")
                .body(body)
                .retrieve()
                .body(ChatResponse.class);

        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new IllegalStateException(EMPTY_RESULT);
        }

        ChatChoice choice = response.choices().getFirst();

        Message message = Message.assistant(
                choice.message().content(),
                choice.message().toolCalls()
        );

        ChatUsage usage = response.usage();

        LlmUsage mappedUsage = usage == null
                ? LlmUsage.empty()
                : new LlmUsage(
                usage.promptTokens(),
                usage.completionTokens(),
                usage.totalTokens(),
                BigDecimal.ZERO
        );

        return new LlmResponse(
                response.id(),
                response.model(),
                message,
                choice.finishReason(),
                mappedUsage
        );
    }

    private Map<String, Object> mapMessage(
            Message message
    ) {
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("role", message.role());

        if (message.content() != null) {
            result.put("content", message.content());
        }

        if (message.toolCalls() != null
                && !message.toolCalls().isEmpty()) {
            result.put("tool_calls", message.toolCalls());
        }

        if (message.toolCallId() != null) {
            result.put("tool_call_id", message.toolCallId());
        }

        if (message.name() != null) {
            result.put("name", message.name());
        }

        return result;
    }

    private Map<String, Object> mapTool(
            ToolDefinition tool
    ) {
        return Map.of(
                "type", "function",
                "function", Map.of(
                        "name", tool.name(),
                        "description", tool.description(),
                        "parameters", tool.parameters()
                )
        );
    }

    public record ChatRequest(
            String model,
            List<Map<String, Object>> messages,
            List<Map<String, Object>> tools,

            @JsonProperty("tool_choice")
            String toolChoice,

            @JsonProperty("max_tokens")
            Integer maxTokens,

            String user,

            Map<String, Object> metadata
    ) {}

    public record ChatResponse(
            String id,
            String model,
            List<ChatChoice> choices,
            ChatUsage usage
    ) {}

    public record ChatChoice(
            ChatMessage message,

            @JsonProperty("finish_reason")
            String finishReason
    ) {}

    public record ChatMessage(
            String role,
            String content,

            @JsonProperty("tool_calls")
            List<ToolCall> toolCalls
    ) {}

    public record ChatUsage(
            @JsonProperty("prompt_tokens")
            long promptTokens,

            @JsonProperty("completion_tokens")
            long completionTokens,

            @JsonProperty("total_tokens")
            long totalTokens
    ) {}
}