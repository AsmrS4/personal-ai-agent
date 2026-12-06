package com.hits.personal_agent_harness.core.memory;

import com.hits.personal_agent_harness.core.tools.ToolExecutionResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ToolExecutionRepository {
    private final JdbcTemplate jdbc;

    public ToolExecutionRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public void save(UUID conversationId, UUID executionId, ToolExecutionResult result) {
        jdbc.update("""
                INSERT INTO tool_executions(
                    id, conversation_id, execution_id, tool_call_id,
                    tool_name, status, output, duration_ms
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (execution_id, tool_call_id) DO NOTHING
                """, UUID.randomUUID(), conversationId, executionId,
                result.toolCallId(), result.toolName(),
                result.success() ? "SUCCESS" : "ERROR",
                result.output(), result.duration().toMillis());
    }
}
