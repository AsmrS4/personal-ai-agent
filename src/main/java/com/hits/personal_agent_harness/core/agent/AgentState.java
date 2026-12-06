package com.hits.personal_agent_harness.core.agent;

import com.hits.personal_agent_harness.core.llm.LlmUsage;
import com.hits.personal_agent_harness.core.tools.ToolExecutionResult;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class AgentState {
    private final UUID executionId;
    private final UUID userId;
    private final UUID conversationId;
    private final UUID workspaceId;
    private final List<AgentMessage> messages = new ArrayList<>();
    private final List<ToolExecutionResult> toolExecutions = new ArrayList<>();

    private AgentStatus status = AgentStatus.RUNNING;
    private int iteration;
    private int toolCallsCount;
    private long inputTokens;
    private long outputTokens;
    private String contextSummary;
    private String finalAnswer;

    public AgentState(AgentRequest request) {
        this.executionId = request.executionId();
        this.userId = request.userId();
        this.conversationId = request.conversationId();
        this.workspaceId = request.workspaceId();
        this.contextSummary = request.contextSummary();
        if (request.history() != null) {
            this.messages.addAll(request.history());
        }
    }

    public void addMessage(AgentMessage message) { messages.add(message); }
    public void addToolExecution(ToolExecutionResult result) {
        toolExecutions.add(result);
        toolCallsCount++;
    }
    public void addUsage(LlmUsage usage) {
        if (usage == null) return;
        inputTokens += usage.promptTokens();
        outputTokens += usage.completionTokens();
    }
    public void nextIteration() { iteration++; }
    public void complete(String answer) { finalAnswer = answer; status = AgentStatus.COMPLETED; }
    public void fail(String error) { finalAnswer = error; status = AgentStatus.FAILED; }
    public void limitReached(String reason) { finalAnswer = reason; status = AgentStatus.LIMIT_REACHED; }
    public boolean isRunning() { return status == AgentStatus.RUNNING; }

    public void replaceHistoryWithSummary(List<AgentMessage> oldMessages, String summary) {
        messages.removeAll(oldMessages);
        contextSummary = summary;
    }

    public String getLastUserMessage() {
        for (int i = messages.size() - 1; i >= 0; i--) {
            if ("user".equals(messages.get(i).role())) {
                return messages.get(i).content();
            }
        }
        return "";
    }

    public LlmUsage getUsage() {
        return new LlmUsage(inputTokens, outputTokens,
                inputTokens + outputTokens, null);
    }
}
