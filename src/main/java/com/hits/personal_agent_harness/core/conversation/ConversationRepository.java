package com.hits.personal_agent_harness.core.conversation;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ConversationRepository {
    private final JdbcTemplate jdbc;

    public ConversationRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public UUID create(UUID userId, UUID workspaceId, String title) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO conversations(id, user_id, workspace_id, title)
                VALUES (?, ?, ?, ?)
                """, id, userId, workspaceId, title);
        return id;
    }

    public Conversation getOwned(UUID conversationId, UUID userId) {
        return jdbc.queryForObject("""
                SELECT id, user_id, workspace_id, title
                FROM conversations WHERE id = ? AND user_id = ?
                """, (rs, row) -> new Conversation(
                rs.getObject("id", UUID.class),
                rs.getObject("user_id", UUID.class),
                rs.getObject("workspace_id", UUID.class),
                rs.getString("title")
        ), conversationId, userId);
    }

    public Optional<Conversation> findLatest(UUID userId) {
        List<Conversation> found = jdbc.query("""
                SELECT id, user_id, workspace_id, title
                FROM conversations
                WHERE user_id = ?
                ORDER BY updated_at DESC
                LIMIT 1
                """, (rs, row) -> new Conversation(
                rs.getObject("id", UUID.class),
                rs.getObject("user_id", UUID.class),
                rs.getObject("workspace_id", UUID.class),
                rs.getString("title")
        ), userId);
        return found.stream().findFirst();
    }

    public List<Conversation> list(UUID userId) {
        return jdbc.query("""
                SELECT id, user_id, workspace_id, title
                FROM conversations
                WHERE user_id = ?
                ORDER BY updated_at DESC
                """, (rs, row) -> new Conversation(
                rs.getObject("id", UUID.class),
                rs.getObject("user_id", UUID.class),
                rs.getObject("workspace_id", UUID.class),
                rs.getString("title")
        ), userId);
    }

    public void touch(UUID conversationId) {
        jdbc.update("UPDATE conversations SET updated_at = NOW() WHERE id = ?", conversationId);
    }
}