package com.hits.personal_agent_harness.core.context;

import com.hits.personal_agent_harness.core.agent.AgentMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContextHistorySelector {
    public List<AgentMessage> selectOldCompletedTurns(List<AgentMessage> messages, int keepRecent) {
        if (messages.size() <= keepRecent + 2) return List.of();
        int cut = messages.size() - keepRecent;

        while (cut < messages.size() && !"user".equals(messages.get(cut).role())) cut++;
        if (cut <= 0 || cut >= messages.size()) return List.of();
        return List.copyOf(messages.subList(0, cut));
    }
}