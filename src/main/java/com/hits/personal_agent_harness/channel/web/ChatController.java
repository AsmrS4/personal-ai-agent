package com.hits.personal_agent_harness.channel.web;

import com.hits.personal_agent_harness.core.agent.AgentMessage;
import com.hits.personal_agent_harness.core.agent.AgentResponse;
import com.hits.personal_agent_harness.core.conversation.ConversationService;
import com.hits.personal_agent_harness.core.conversation.CurrentUserService;
import com.hits.personal_agent_harness.core.memory.ShortTermMemory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ChatController {
    private final ConversationService conversations;
    private final CurrentUserService currentUser;
    private final ShortTermMemory memory;

    @GetMapping("/")
    public String index(
            @RequestParam(required = false) UUID conversationId,
            Model model
    ) {
        UUID userId = currentUser.currentUserId();

        if (conversationId == null) {
            UUID id = conversations.getOrCreateConversation(userId);
            return "redirect:/?conversationId=" + id;
        }

        conversationId = conversations
                .getConversation(userId, conversationId)
                .id();

        model.addAttribute("projectName", "HIT's AI-agent");
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("conversations", conversations.list(userId));

        return "chat";
    }

    @GetMapping("/api/conversations")
    @ResponseBody
    public Object list() {
        return conversations.list(currentUser.currentUserId());
    }

    @GetMapping("/api/conversations/{id}/messages")
    @ResponseBody
    public List<AgentMessage> messages(@PathVariable UUID id) {
        conversations.getConversation(currentUser.currentUserId(), id);
        return memory.loadAll(id);
    }

    @PostMapping("/api/conversations")
    @ResponseBody
    public ConversationCreated create(@RequestBody CreateConversationRequest request) {
        UUID id = conversations.createConversation(
                currentUser.currentUserId(), request.title());
        return new ConversationCreated(id);
    }

    @PostMapping("/api/conversations/{id}/messages")
    @ResponseBody
    public AgentResponse send(@PathVariable UUID id,
                              @RequestBody SendMessageRequest request) {
        return conversations.sendMessage(
                currentUser.currentUserId(), id, request.message());
    }

    public record SendMessageRequest(String message) {}
    public record CreateConversationRequest(String title) {}
    public record ConversationCreated(UUID conversationId) {}
}
