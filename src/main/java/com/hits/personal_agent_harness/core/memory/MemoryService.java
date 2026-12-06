package com.hits.personal_agent_harness.core.memory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MemoryService {
    private final LongTermMemory memory;
    private final int retrievalLimit;

    public MemoryService(
            LongTermMemory memory,
            @Value("${memory.retrieval-limit:5}") int retrievalLimit
    ) {
        this.memory = memory;
        this.retrievalLimit = retrievalLimit;
    }

    public List<MemoryItem> retrieve(UUID userId, UUID workspaceId, String query) {
        return memory.search(userId, workspaceId, query, retrievalLimit);
    }

    public void remember(UUID userId, UUID workspaceId, String category, String content) {
        memory.save(userId, workspaceId, category, content);
    }
}
