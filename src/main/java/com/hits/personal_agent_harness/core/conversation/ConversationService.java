package com.hits.personal_agent_harness.core.conversation;

import com.hits.personal_agent_harness.core.agent.AgentLoop;
import com.hits.personal_agent_harness.core.agent.AgentRequest;
import com.hits.personal_agent_harness.core.agent.AgentResponse;
import com.hits.personal_agent_harness.core.memory.ShortTermMemory;
import com.hits.personal_agent_harness.core.workspace.WorkspaceService;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class ConversationService {
    private final AgentLoop agentLoop;
    private final ShortTermMemory memory;
    private final ConversationRepository conversations;
    private final WorkspaceService workspaces;
    private final ConversationLockService locks;

    public ConversationService(AgentLoop agentLoop,
                               ShortTermMemory memory,
                               ConversationRepository conversations,
                               WorkspaceService workspaces,
                               ConversationLockService locks) {
        this.agentLoop = agentLoop;
        this.memory = memory;
        this.conversations = conversations;
        this.workspaces = workspaces;
        this.locks = locks;
    }

    public UUID createConversation(UUID userId, String title) {
        UUID workspaceId = workspaces.getDefaultWorkspaceId(userId);
        return conversations.create(userId, workspaceId, title == null ? "Новый диалог" : title);
    }

    public UUID getOrCreateConversation(UUID userId) {
        return conversations.findLatest(userId)
                .map(Conversation::id)
                .orElseGet(() -> createConversation(userId, "Новый диалог"));
    }

    public Conversation getConversation(UUID userId, UUID conversationId) {
        return conversations.getOwned(conversationId, userId);
    }

    public java.util.List<Conversation> list(UUID userId) {
        return conversations.list(userId);
    }

    public AgentResponse sendMessage(UUID userId, UUID conversationId, String message) {
        ReentrantLock lock = locks.getLock(conversationId);
        if (!lock.tryLock()) {
            throw new ConversationBusyException("Диалог уже обрабатывает другое сообщение");
        }
        try {
            Conversation conversation = conversations.getOwned(conversationId, userId);
            ShortTermMemory.ConversationContext history =
                    memory.loadContext(conversationId, 30);

            UUID executionId = UUID.randomUUID();

            AgentRequest request = new AgentRequest(
                    executionId,
                    userId,
                    conversationId,
                    conversation.workspaceId(),
                    message,
                    null,
                    history.summary(),
                    history.messages()
            );

            AgentResponse response = agentLoop.run(request);
            conversations.touch(conversationId);
            return response;
        } finally {
            lock.unlock();
        }
    }

    public static class ConversationBusyException extends RuntimeException {
        public ConversationBusyException(String message) { super(message); }
    }
}

