package com.hits.personal_agent_harness.core.memory;

import com.hits.personal_agent_harness.core.llm.LlmUsage;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UsageRepository {
    private final JdbcTemplate jdbc;

    public void save(UUID conversationId, UUID executionId, String model, LlmUsage usage) {
        if (usage == null) return;
        jdbc.update("""
                INSERT INTO llm_usage(
                    id, conversation_id, execution_id, model,
                    input_tokens, output_tokens, total_tokens, estimated_cost
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), conversationId, executionId, model,
                usage.promptTokens(), usage.completionTokens(), usage.totalTokens(),
                usage.estimatedCost());
    }
}
