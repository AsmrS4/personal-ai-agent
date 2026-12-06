package com.hits.personal_agent_harness.core.context;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ContextSnapshotRepository {
    private final JdbcTemplate jdbc;

    public void save(
            UUID conversationId,
            UUID executionId,
            String summary,
            long messageSequence
    ) {
        jdbc.update("""
                INSERT INTO context_snapshots(
                    id, conversation_id, execution_id, summary, message_sequence
                ) VALUES (?, ?, ?, ?, ?)
                """, UUID.randomUUID(), conversationId, executionId, summary, messageSequence);
    }
}