package com.hits.personal_agent_harness.core.agent;

import com.hits.personal_agent_harness.core.llm.LlmUsage;
import com.hits.personal_agent_harness.core.tools.ToolExecutionResult;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Getter
public class AgentState {
    private UUID taskId;
    private UUID userId;
    private UUID conversationId;
    private UUID workspaceId;

    private final String LIMIT_REACHED_MESSAGE = "Достигнут лимит выполнения задачи";

    private AgentStatus status = AgentStatus.RUNNING;
    private ExecutionMetrics metrics;
    private ExecutionRegistry history;
    private String finalAnswer;

    public void addMessage(Message message) {
        this.history.addMessage(message);
    }

    public void addToolExecution(ToolExecutionResult executionResult) {
        this.history.addToolExecution(executionResult);
        this.metrics.callIncrease();
    }

    public void increaseIteration() {
        this.metrics.increaseIteration();
    }

    public void complete(String answer) {
        this.finalAnswer = answer;
        this.status = AgentStatus.COMPLETED;
    }

    public void fail(String error) {
        this.finalAnswer = error;
        this.status = AgentStatus.FAILED;
    }

    public void limitReached() {
        this.finalAnswer = LIMIT_REACHED_MESSAGE;
        this.status = AgentStatus.LIMIT_REACHED;
    }

    public void addUsage(LlmUsage usage) {
        if (usage == null) return;
        metrics.updateInputCount(usage.promptTokens());
        metrics.updateOutputCount(usage.completionTokens());
    }

    public boolean isRunning() {
        return this.status == AgentStatus.RUNNING;
    }

    public LlmUsage getTotalUsage() {
        long inputTokens = metrics.getInputTokenCount();
        long outputTokens = metrics.getOutputTokenCount();

        return new LlmUsage(
                inputTokens,
                outputTokens,
                inputTokens + outputTokens,
                java.math.BigDecimal.ZERO
        );
    }
}
