package com.hits.personal_agent_harness.core.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class AgentMetrics {
    private final Counter llmRequests;
    private final Counter toolExecutions;
    private final Counter successfulRuns;
    private final Counter failedRuns;

    public AgentMetrics(MeterRegistry registry) {
        llmRequests = registry.counter("llm.requests");
        toolExecutions = registry.counter("tools.executions");
        successfulRuns = registry.counter("executions.success");
        failedRuns = registry.counter("executions.failed");
    }

    public void llmRequest() { llmRequests.increment(); }
    public void toolExecuted() { toolExecutions.increment(); }
    public void success() { successfulRuns.increment(); }
    public void failed() { failedRuns.increment(); }
}
