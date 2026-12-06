package com.hits.personal_agent_harness.core.context;

import com.hits.personal_agent_harness.configuration.agent.AgentProperties;
import com.hits.personal_agent_harness.core.agent.AgentMessage;
import com.hits.personal_agent_harness.core.agent.AgentState;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContextWindowManager {
    private final TokenEstimator estimator;
    private final ContextCompactor compactor;
    private final ContextHistorySelector selector;
    private final ContextSnapshotRepository snapshots;
    private final AgentProperties properties;

    public ContextWindowManager(TokenEstimator estimator,
                                ContextCompactor compactor,
                                ContextHistorySelector selector,
                                ContextSnapshotRepository snapshots,
                                AgentProperties properties) {
        this.estimator = estimator;
        this.compactor = compactor;
        this.selector = selector;
        this.snapshots = snapshots;
        this.properties = properties;
    }

    public void checkAndCompact(AgentState state) {
        int estimated = estimator.estimate(state.getMessages())
                + estimator.estimate(state.getContextSummary());
        int threshold = (int) (properties.maxContextTokens() * properties.contextThreshold());
        if (estimated < threshold) return;

        List<AgentMessage> oldMessages =
                selector.selectOldCompletedTurns(state.getMessages(), 10);
        if (oldMessages.isEmpty()) {
            throw new IllegalStateException(
                    "Context is too large but no complete old turn can be compacted");
        }

        String summary = compactor.compact(oldMessages, state);
        AgentMessage lastCompacted = oldMessages.get(oldMessages.size() - 1);
        if (lastCompacted.sequenceNumber() == null) {
            throw new IllegalStateException("Cannot compact messages without persisted sequence numbers");
        }
        snapshots.save(
                state.getConversationId(),
                state.getExecutionId(),
                summary,
                lastCompacted.sequenceNumber()
        );
        state.replaceHistoryWithSummary(oldMessages, summary);
    }
}
