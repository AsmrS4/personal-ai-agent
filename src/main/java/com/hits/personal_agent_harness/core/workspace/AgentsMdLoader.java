package com.hits.personal_agent_harness.core.workspace;

import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class AgentsMdLoader {
    public List<String> loadFor(Path workspaceRoot, Path target) throws Exception {
        Path root = workspaceRoot.toRealPath();
        Path absolute = target.isAbsolute() ? target.normalize() : root.resolve(target).normalize();
        if (!absolute.startsWith(root)) throw new SecurityException("Target outside workspace");

        Path directory = Files.isDirectory(absolute) ? absolute.toRealPath() : absolute.getParent();
        if (directory == null || !directory.startsWith(root)) {
            throw new SecurityException("Invalid target directory");
        }

        List<Path> hierarchy = new ArrayList<>();
        for (Path current = directory; current != null && current.startsWith(root); current = current.getParent()) {
            hierarchy.add(current);
            if (current.equals(root)) break;
        }
        Collections.reverse(hierarchy);

        List<String> result = new ArrayList<>();
        for (Path dir : hierarchy) {
            Path file = dir.resolve("AGENTS.md");
            if (Files.isRegularFile(file) && !Files.isSymbolicLink(file)) {
                Path real = file.toRealPath();
                if (!real.startsWith(root)) throw new SecurityException("AGENTS.md outside workspace");
                result.add("# Instructions from " + root.relativize(file) + "\n"
                        + Files.readString(real));
            }
        }
        return result;
    }
}
