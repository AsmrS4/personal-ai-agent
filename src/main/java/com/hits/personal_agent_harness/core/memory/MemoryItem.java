package com.hits.personal_agent_harness.core.memory;

import java.util.UUID;

public record MemoryItem(UUID id, String category, String content, double score) {}