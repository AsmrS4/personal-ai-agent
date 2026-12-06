package com.hits.personal_agent_harness.core.memory;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class LongTermMemory {
    private final JdbcTemplate jdbc;

    public LongTermMemory(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public void save(UUID userId, UUID workspaceId, String category, String content) {
        jdbc.update("""
                INSERT INTO memory_items(id, user_id, workspace_id, category, content)
                VALUES (?, ?, ?, ?, ?)
                """, UUID.randomUUID(), userId, workspaceId, category, content);
    }

    public List<MemoryItem> search(UUID userId, UUID workspaceId, String query, int limit) {
        if (query == null || query.isBlank()) return List.of();
        String tsQuery = query.trim();
        return jdbc.query("""
                SELECT id, category, content,
                       ts_rank(search_vector, websearch_to_tsquery('simple', ?)) AS score
                FROM memory_items
                WHERE user_id = ?
                  AND (workspace_id IS NULL OR workspace_id = ?)
                  AND search_vector @@ websearch_to_tsquery('simple', ?)
                ORDER BY score DESC, created_at DESC
                LIMIT ?
                """, (rs, row) -> new MemoryItem(
                rs.getObject("id", UUID.class),
                rs.getString("category"),
                rs.getString("content"),
                rs.getDouble("score")
        ), tsQuery, userId, workspaceId, tsQuery, limit);
    }
}
