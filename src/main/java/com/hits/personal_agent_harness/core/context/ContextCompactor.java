package com.hits.personal_agent_harness.core.context;

import com.hits.personal_agent_harness.core.agent.AgentMessage;
import com.hits.personal_agent_harness.core.agent.AgentState;

import java.util.List;

public interface ContextCompactor {
    String compact(List<AgentMessage> messages, AgentState state);
}
