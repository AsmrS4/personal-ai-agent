package com.hits.personal_agent_harness.core.workspace;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class PathSecurityValidator {

    public Path resolveExisting(Path workspaceRoot, String relativePath) throws IOException {
        Path root = workspaceRoot.toRealPath();
        Path candidate = root.resolve(relativePath).normalize();
        if (!candidate.startsWith(root)) {
            throw new SecurityException("Path is outside workspace");
        }
        Path real = candidate.toRealPath();
        if (!real.startsWith(root)) {
            throw new SecurityException("Path or symbolic link is outside workspace");
        }
        return real;
    }

    public Path resolveForWrite(Path workspaceRoot, String relativePath) throws IOException {
        Path root = workspaceRoot.toRealPath();
        Path candidate = root.resolve(relativePath).normalize();
        if (!candidate.startsWith(root)) {
            throw new SecurityException("Path is outside workspace");
        }
        Path parent = candidate.getParent();
        if (parent == null || !parent.toRealPath().startsWith(root)) {
            throw new SecurityException("Parent directory is outside workspace");
        }
        if (Files.exists(candidate) && Files.isSymbolicLink(candidate)) {
            throw new SecurityException("Symbolic links are not allowed");
        }
        return candidate;
    }
}

