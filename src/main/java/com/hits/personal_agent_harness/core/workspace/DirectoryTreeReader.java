package com.hits.personal_agent_harness.core.workspace;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

@Component
public class DirectoryTreeReader {
    private static final List<String> EXCLUDED = List.of(
            ".git", ".gradle", "build", "target", "node_modules"
    );

    public List<String> read(Path root, int maxDepth, int maxEntries) throws IOException {
        List<String> lines = new ArrayList<>();
        Path base = root.toRealPath();
        Files.walkFileTree(base, java.util.EnumSet.noneOf(java.nio.file.FileVisitOption.class),
                maxDepth, new SimpleFileVisitor<>() {
                    @Override
                    public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                        if (!dir.equals(base) && EXCLUDED.contains(dir.getFileName().toString())) {
                            return FileVisitResult.SKIP_SUBTREE;
                        }
                        if (lines.size() >= maxEntries) return FileVisitResult.TERMINATE;
                        if (!dir.equals(base)) add(dir, "[DIR] ");
                        return lines.size() >= maxEntries
                                ? FileVisitResult.TERMINATE : FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                        if (!Files.isSymbolicLink(file)) add(file, "[FILE] ");
                        return lines.size() >= maxEntries
                                ? FileVisitResult.TERMINATE : FileVisitResult.CONTINUE;
                    }

                    private void add(Path path, String prefix) {
                        int depth = base.relativize(path).getNameCount();
                        lines.add("  ".repeat(Math.max(0, depth - 1))
                                + prefix + path.getFileName());
                    }
                });
        return lines;
    }
}
