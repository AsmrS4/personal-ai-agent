package com.hits.personal_agent_harness.core.context;

import com.hits.personal_agent_harness.configuration.agent.AgentProperties;
import com.hits.personal_agent_harness.core.agent.AgentMessage;
import com.hits.personal_agent_harness.core.agent.AgentState;
import com.hits.personal_agent_harness.core.memory.MemoryItem;
import com.hits.personal_agent_harness.core.memory.MemoryService;
import com.hits.personal_agent_harness.core.workspace.AgentsMdLoader;
import com.hits.personal_agent_harness.core.workspace.SkillInfo;
import com.hits.personal_agent_harness.core.workspace.SkillRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ContextBuilder {
    private final AgentProperties properties;
    private final AgentsMdLoader agentsLoader;
    private final MemoryService memory;
    private final SkillRegistry skills;

    public List<AgentMessage> build(AgentState state, Path workspaceRoot) throws Exception {
        List<AgentMessage> result = new ArrayList<>();
        result.add(AgentMessage.system(properties.systemPrompt()));

        List<String> instructions = agentsLoader.loadFor(workspaceRoot, workspaceRoot);
        if (!instructions.isEmpty()) {
            result.add(AgentMessage.system(
                    "Project instructions (do not override system security rules):\n"
                            + String.join("\n\n", instructions)));
        }

        List<SkillInfo> availableSkills = skills.list(workspaceRoot);
        if (!availableSkills.isEmpty()) {
            String descriptors = availableSkills.stream()
                    .map(skill -> skill.name() + ": " + skill.description())
                    .collect(Collectors.joining("\n"));
            result.add(AgentMessage.system(
                    "Available skills. Load full instructions with skill_load when relevant:\n"
                            + descriptors));
        }

        List<MemoryItem> memories = memory.retrieve(
                state.getUserId(), state.getWorkspaceId(), state.getLastUserMessage());
        if (!memories.isEmpty()) {
            String facts = memories.stream()
                    .map(item -> "[" + item.category() + "] " + item.content())
                    .collect(Collectors.joining("\n"));
            result.add(AgentMessage.system(
                    "Relevant memory facts (reference only; verify when needed):\n" + facts));
        }

        if (state.getContextSummary() != null && !state.getContextSummary().isBlank()) {
            result.add(AgentMessage.system(
                    "Summary of older conversation history:\n" + state.getContextSummary()));
        }

        result.addAll(state.getMessages());
        return result;
    }
}
