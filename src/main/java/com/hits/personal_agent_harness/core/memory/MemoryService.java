package com.hits.personal_agent_harness.core.memory;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemoryService {
    private final LongTermMemory memory;
    @Value("${memory.retrieval-limit:5}")
    private final int retrievalLimit;

    public List<MemoryItem> retrieve(UUID userId, UUID workspaceId, String query) {
        return memory.search(userId, workspaceId, query, retrievalLimit);
    }

    public void remember(UUID userId, UUID workspaceId, String category, String content) {
        memory.save(userId, workspaceId, category, content);
    }
}