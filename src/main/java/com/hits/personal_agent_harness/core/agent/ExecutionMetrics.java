package com.hits.personal_agent_harness.core.agent;

import lombok.Data;

@Data
public class ExecutionMetrics {
    private int currentIteration = 0;
    private int toolCallsCount = 0;
    private long inputTokenCount = 0L;
    private long outputTokenCount = 0L;

    public void increaseIteration() {
        this.currentIteration++;
    }

    public void callIncrease() {
        this.toolCallsCount++;
    }

    public void updateInputCount(long inputTokenCount) {
        this.inputTokenCount += inputTokenCount;
    }

    public void updateOutputCount(long outputTokenCount) {
        this.outputTokenCount = outputTokenCount;
    }
}
