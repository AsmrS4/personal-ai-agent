package com.hits.personal_agent_harness.core.agent;

import com.hits.personal_agent_harness.core.tools.ToolExecutionResult;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ExecutionRegistry {
    private final List<Message> messages = new ArrayList<>();
    private final List<ToolExecutionResult> results = new ArrayList<>();

    public void addToolExecution(ToolExecutionResult result) {
        this.results.add(result);
    }

    public void addMessage(Message message) {
        this.messages.add(message);
    }
}
