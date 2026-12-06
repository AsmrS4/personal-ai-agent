package com.hits.personal_agent_harness.core.workspace;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JdbcWorkspaceService implements WorkspaceService {
    private final JdbcTemplate jdbc;

    @Override
    public Path getRoot(UUID userId, UUID workspaceId) {
        String root = jdbc.queryForObject("""
                SELECT root_path FROM workspaces WHERE id = ? AND user_id = ?
                """, String.class, workspaceId, userId);
        if (root == null) throw new SecurityException("Workspace not found");
        return Path.of(root).toAbsolutePath().normalize();
    }

    @Override
    public UUID getDefaultWorkspaceId(UUID userId) {
        return jdbc.queryForObject("""
                SELECT id FROM workspaces WHERE user_id = ? ORDER BY created_at LIMIT 1
                """, (rs, row) -> rs.getObject(1, UUID.class), userId);
    }
}
