package com.hits.personal_agent_harness.core.workspace;

import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class SkillRegistry {
    private final Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));

    public List<SkillInfo> list(Path workspaceRoot) throws Exception {
        Path root = workspaceRoot.toRealPath().resolve("skills");
        if (!Files.isDirectory(root)) return List.of();

        List<SkillInfo> result = new ArrayList<>();
        try (var dirs = Files.list(root)) {
            for (Path directory : dirs.filter(Files::isDirectory).toList()) {
                Path file = directory.resolve("SKILL.md");
                if (!Files.isRegularFile(file) || Files.isSymbolicLink(file)) continue;
                if (!file.toRealPath().startsWith(root.toRealPath())) continue;

                String content = Files.readString(file);
                Map<?, ?> metadata = parseFrontMatter(content);
                if (metadata == null) continue;

                Object nameValue = metadata.get("name");
                String name = nameValue == null ? directory.getFileName().toString() : nameValue.toString();
                Object descriptionValue = metadata.get("description");
                String description = descriptionValue == null ? "" : descriptionValue.toString();
                result.add(new SkillInfo(name, description, file));
            }
        }
        return result;
    }

    public String load(Path workspaceRoot, String name) throws Exception {
        return list(workspaceRoot).stream()
                .filter(skill -> skill.name().equals(name))
                .findFirst()
                .map(skill -> {
                    try { return Files.readString(skill.skillFile()); }
                    catch (Exception e) { throw new IllegalStateException(e); }
                })
                .orElseThrow(() -> new IllegalArgumentException("Skill not found: " + name));
    }

    private Map<?, ?> parseFrontMatter(String content) {
        if (!content.startsWith("---")) return null;
        int end = content.indexOf("\n---", 3);
        if (end < 0) return null;
        Object parsed = yaml.load(content.substring(3, end));
        return parsed instanceof Map<?, ?> map ? map : null;
    }
}
