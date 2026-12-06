package com.hits.personal_agent_harness.core.context;

import com.hits.personal_agent_harness.core.agent.AgentMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TokenEstimator {
    public int estimate(String text) {
        return text == null ? 0 : (int) Math.ceil(text.length() / 3.0);
    }

    public int estimate(List<AgentMessage> messages) {
        int total = 0;
        for (AgentMessage message : messages) {
            total += 4 + estimate(message.content());
            if (message.toolCalls() != null) total += estimate(message.toolCalls().toString());
        }
        return total;
    }
}