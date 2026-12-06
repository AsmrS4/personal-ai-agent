package com.hits.personal_agent_harness.core.conversation;


import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class ConversationLockService {
    private final ConcurrentHashMap<UUID, ReentrantLock> locks = new ConcurrentHashMap<>();

    public ReentrantLock getLock(UUID conversationId) {
        return locks.computeIfAbsent(conversationId, ignored -> new ReentrantLock());
    }
}

