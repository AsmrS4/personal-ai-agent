package com.hits.personal_agent_harness.core.agent;

import com.hits.personal_agent_harness.configuration.agent.AgentProperties;
import com.hits.personal_agent_harness.core.context.ContextBuilder;
import com.hits.personal_agent_harness.core.context.ContextWindowManager;
import com.hits.personal_agent_harness.core.llm.LlmGatewayClient;
import com.hits.personal_agent_harness.core.llm.LlmRequest;
import com.hits.personal_agent_harness.core.llm.LlmResponse;
import com.hits.personal_agent_harness.core.memory.ShortTermMemory;
import com.hits.personal_agent_harness.core.memory.ToolExecutionRepository;
import com.hits.personal_agent_harness.core.memory.UsageRepository;
import com.hits.personal_agent_harness.core.observability.AgentMetrics;
import com.hits.personal_agent_harness.core.observability.AgentTracing;
import com.hits.personal_agent_harness.core.tools.*;
import com.hits.personal_agent_harness.core.workspace.WorkspaceService;
import io.micrometer.observation.Observation;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgentLoop {
    private static final Logger log = LoggerFactory.getLogger(AgentLoop.class);

    private final LlmGatewayClient llm;
    private final AgentToolRegistry registry;
    private final ToolExecutor executor;
    private final ContextBuilder contextBuilder;
    private final ContextWindowManager contextManager;
    private final WorkspaceService workspaceService;
    private final ShortTermMemory memory;
    private final ToolExecutionRepository toolExecutions;
    private final UsageRepository usageRepository;
    private final AgentProperties properties;
    private final AgentMetrics metrics;
    private final AgentTracing tracing;

    public AgentResponse run(AgentRequest request) {
        Instant started = Instant.now();
        Observation observation = tracing.start("agent.run");
        observation.lowCardinalityKeyValue("channel", "conversation");
        observation.highCardinalityKeyValue("execution.id", request.executionId().toString());

        AgentState state = new AgentState(request);
        try {
            AgentMessage savedUserMessage = memory.save(
                    request.conversationId(),
                    request.executionId(),
                    AgentMessage.user(request.message())
            );
            state.addMessage(savedUserMessage);

            Path root = workspaceService.getRoot(request.userId(), request.workspaceId());
            ToolContext toolContext = new ToolContext(
                    request.executionId(), request.userId(), request.conversationId(),
                    request.workspaceId(), root);

            while (state.isRunning()) {
                if (state.getIteration() >= properties.maxIterations()) {
                    state.limitReached("Достигнут лимит итераций Agent Loop.");
                    break;
                }
                if (Duration.between(started, Instant.now()).compareTo(properties.maxExecutionDuration()) > 0) {
                    state.limitReached("Превышено максимальное время выполнения.");
                    break;
                }

                try {
                    contextManager.checkAndCompact(state);
                    List<AgentMessage> messages = contextBuilder.build(state, root);
                    String model = request.modelAlias() == null || request.modelAlias().isBlank()
                            ? properties.defaultModel() : request.modelAlias();

                    boolean toolsAvailable = state.getToolCallsCount() < properties.maxToolCalls();
                    LlmRequest llmRequest = new LlmRequest(
                            model,
                            messages,
                            toolsAvailable ? registry.getDefinitions() : List.of(),
                            toolsAvailable ? "auto" : "none",
                            properties.maxOutputTokens(),
                            request.userId(),
                            request.executionId());

                    metrics.llmRequest();
                    LlmResponse response = llm.complete(llmRequest);
                    if (response == null || response.message() == null) {
                        throw new IllegalStateException("LLM returned an empty message");
                    }

                    state.addUsage(response.usage());
                    usageRepository.save(request.conversationId(), request.executionId(),
                            response.model() == null ? model : response.model(), response.usage());
                    state.nextIteration();

                    AgentMessage assistant = memory.save(
                            request.conversationId(), request.executionId(), response.message());
                    state.addMessage(assistant);

                    List<ToolCall> calls = assistant.toolCalls();
                    if (calls == null || calls.isEmpty()) {
                        if (assistant.content() == null || assistant.content().isBlank()) {
                            throw new IllegalStateException("LLM returned neither text nor tool calls");
                        }
                        state.complete(assistant.content());
                        break;
                    }

                    boolean toolLimitReached = false;
                    for (ToolCall call : calls) {
                        ToolExecutionResult result;
                        if (state.getToolCallsCount() >= properties.maxToolCalls()) {
                            toolLimitReached = true;
                            result = new ToolExecutionResult(
                                    call.id(),
                                    call.function() == null ? "unknown" : call.function().name(),
                                    false,
                                    "Tool-call limit reached; this call was not executed.",
                                    Duration.ZERO);
                        } else {
                            result = executor.execute(
                                    call, toolContext, properties.maxToolOutputChars());
                        }

                        state.addToolExecution(result);
                        metrics.toolExecuted();

                        AgentMessage toolMessage = memory.save(
                                request.conversationId(),
                                request.executionId(),
                                result.toMessage());
                        state.addMessage(toolMessage);
                        toolExecutions.save(request.conversationId(), request.executionId(), result);
                    }

                    if (toolLimitReached) {
                        state.limitReached("Достигнут лимит вызовов инструментов.");
                        break;
                    }
                } catch (Exception e) {
                    log.error("Agent execution failed; executionId={}", request.executionId(), e);
                    state.fail("Ошибка выполнения агента: " + safeMessage(e));
                }
            }

            if (state.getStatus() == AgentStatus.COMPLETED) {
                metrics.success();
            } else {
                metrics.failed();
                if (state.getFinalAnswer() != null && !state.getFinalAnswer().isBlank()) {
                    AgentMessage failureMessage = AgentMessage.assistant(state.getFinalAnswer(), null);
                    memory.save(request.conversationId(), request.executionId(), failureMessage);
                }
            }

            return AgentResponse.from(state, Duration.between(started, Instant.now()));
        } finally {
            observation.stop();
        }
    }

    private String safeMessage(Exception exception) {
        String message = exception.getMessage();
        return message == null ? exception.getClass().getSimpleName() : message;
    }
}

