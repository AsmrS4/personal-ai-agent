package com.hits.personal_agent_harness.core.agent;

import com.hits.personal_agent_harness.core.tools.AgentToolRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AgentLoop {
    private final AgentToolRegistry toolRegistry;
    private final AgentState state;
}
