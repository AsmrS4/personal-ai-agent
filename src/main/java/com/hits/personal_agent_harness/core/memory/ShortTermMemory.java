package com.hits.personal_agent_harness.core.memory;

import com.hits.personal_agent_harness.core.agent.AgentMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShortTermMemory {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public AgentMessage save(UUID conversationId, UUID executionId, AgentMessage message) {
        try {
            String json = mapper.writeValueAsString(message);
            Long sequence = jdbc.queryForObject("""
                    INSERT INTO messages(
                        id, conversation_id, execution_id, role, content, metadata
                    ) VALUES (?, ?, ?, ?, ?, CAST(? AS JSONB))
                    RETURNING sequence_number
                    """, Long.class, UUID.randomUUID(), conversationId, executionId,
                    message.role(), message.content(), json);
            return message.withSequenceNumber(sequence);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot save conversation message", e);
        }
    }

    public ConversationContext loadContext(UUID conversationId, int limit) {
        List<Snapshot> snapshots = jdbc.query("""
                SELECT summary, message_sequence
                FROM context_snapshots
                WHERE conversation_id = ?
                ORDER BY created_at DESC
                LIMIT 1
                """, (rs, row) -> new Snapshot(
                rs.getString("summary"), rs.getLong("message_sequence")
        ), conversationId);

        Snapshot snapshot = snapshots.isEmpty() ? null : snapshots.get(0);
        Long afterSequence = snapshot == null ? null : snapshot.messageSequence();
        List<AgentMessage> messages = loadRecentMessages(
                conversationId, afterSequence, Math.max(1, limit));
        return new ConversationContext(
                snapshot == null ? null : snapshot.summary(), messages);
    }

    public List<AgentMessage> loadAll(UUID conversationId) {
        return jdbc.query("""
                SELECT metadata, sequence_number FROM messages
                WHERE conversation_id = ?
                ORDER BY sequence_number ASC
                """, (rs, row) -> deserialize(rs.getString("metadata"))
                .withSequenceNumber(rs.getLong("sequence_number")), conversationId);
    }

    private List<AgentMessage> loadRecentMessages(
            UUID conversationId, Long afterSequence, int limit) {
        int fetchLimit = limit + 100;
        List<AgentMessage> recent;
        if (afterSequence == null) {
            recent = jdbc.query("""
                    SELECT metadata, sequence_number FROM (
                        SELECT metadata, sequence_number
                        FROM messages
                        WHERE conversation_id = ?
                        ORDER BY sequence_number DESC
                        LIMIT ?
                    ) recent
                    ORDER BY sequence_number ASC
                    """, (rs, row) -> deserialize(rs.getString("metadata"))
                            .withSequenceNumber(rs.getLong("sequence_number")),
                    conversationId, fetchLimit);
        } else {
            recent = jdbc.query("""
                    SELECT metadata, sequence_number FROM (
                        SELECT metadata, sequence_number
                        FROM messages
                        WHERE conversation_id = ? AND sequence_number > ?
                        ORDER BY sequence_number DESC
                        LIMIT ?
                    ) recent
                    ORDER BY sequence_number ASC
                    """, (rs, row) -> deserialize(rs.getString("metadata"))
                            .withSequenceNumber(rs.getLong("sequence_number")),
                    conversationId, afterSequence, fetchLimit);
        }

        if (recent.size() <= limit) return recent;

        int start = recent.size() - limit;
        while (start > 0 && !"user".equals(recent.get(start).role())) {
            start--;
        }
        if (!"user".equals(recent.get(start).role())) {
            return List.of();
        }
        return List.copyOf(recent.subList(start, recent.size()));
    }

    private AgentMessage deserialize(String json) {
        try {
            return mapper.readValue(json, AgentMessage.class);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot deserialize message", e);
        }
    }

    public record ConversationContext(String summary, List<AgentMessage> messages) {}
    private record Snapshot(String summary, long messageSequence) {}
}
