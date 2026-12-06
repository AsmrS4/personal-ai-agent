package com.hits.personal_agent_harness.channel.web;

import com.hits.personal_agent_harness.core.conversation.CurrentUserService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class UsageController {
    private final JdbcTemplate jdbc;
    private final CurrentUserService currentUser;

    public UsageController(JdbcTemplate jdbc, CurrentUserService currentUser) {
        this.jdbc = jdbc;
        this.currentUser = currentUser;
    }

    @GetMapping("/api/usage")
    public UsageSummary usage() {
        UUID userId = currentUser.currentUserId();
        return jdbc.queryForObject("""
                SELECT COUNT(*) AS requests,
                       COALESCE(SUM(input_tokens), 0) AS input_tokens,
                       COALESCE(SUM(output_tokens), 0) AS output_tokens,
                       COALESCE(SUM(total_tokens), 0) AS total_tokens,
                       COALESCE(SUM(estimated_cost), 0) AS estimated_cost
                FROM llm_usage
                WHERE conversation_id IN (
                    SELECT id FROM conversations WHERE user_id = ?
                )
                """, (rs, row) -> new UsageSummary(
                rs.getLong("requests"),
                rs.getLong("input_tokens"),
                rs.getLong("output_tokens"),
                rs.getLong("total_tokens"),
                rs.getBigDecimal("estimated_cost")
        ), userId);
    }

    public record UsageSummary(long requests, long inputTokens, long outputTokens,
                               long totalTokens, java.math.BigDecimal estimatedCost) {}
}

