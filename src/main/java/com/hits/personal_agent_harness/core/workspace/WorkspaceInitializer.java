package com.hits.personal_agent_harness.core.workspace;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Configuration
@EnableConfigurationProperties({WorkspaceProperties.class})
public class WorkspaceInitializer {
    @Bean
    ApplicationRunner initializeDemoData(
            JdbcTemplate jdbc,
            @Value("${user.user-id}") UUID userId,
            @Value("${user.username:demo}") String username,
            WorkspaceProperties properties
    ) {
        return args -> {
            Path root = Path.of(properties.root()).toAbsolutePath().normalize();
            Files.createDirectories(root);
            UUID workspaceId = UUID.nameUUIDFromBytes(
                    (userId + ":" + properties.defaultName()).getBytes(java.nio.charset.StandardCharsets.UTF_8));

            jdbc.update("""
                    INSERT INTO users(id, username)
                    VALUES (?, ?)
                    ON CONFLICT (id) DO UPDATE SET username = EXCLUDED.username
                    """, userId, username);

            jdbc.update("""
                    INSERT INTO workspaces(id, user_id, name, root_path)
                    VALUES (?, ?, ?, ?)
                    ON CONFLICT (id) DO UPDATE SET root_path = EXCLUDED.root_path
                    """, workspaceId, userId, properties.defaultName(), root.toString());

            Path agents = root.resolve("AGENTS.md");
            if (Files.notExists(agents)) {
                Files.writeString(agents, "# Workspace instructions\n\nWork only inside this workspace.\n");
            }
            Path skills = root.resolve("skills").resolve("java-development");
            Files.createDirectories(skills);
            Path skill = skills.resolve("SKILL.md");
            if (Files.notExists(skill)) {
                Files.writeString(skill, """
                        ---
                        name: java-development
                        description: Guidelines for Java, Spring Boot and Gradle development.
                        ---

                        # Java Development

                        - Prefer constructor injection.
                        - Keep methods small and testable.
                        - Add tests for business logic.
                        """);
            }
        };
    }
}
