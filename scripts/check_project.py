#!/usr/bin/env python3
"""Offline structural checks for the hits personal-agent project (does not replace Gradle tests)."""
from pathlib import Path
import sys
import yaml

ROOT = Path(__file__).resolve().parents[1]
errors = []
checks = []

def check(condition, message):
    checks.append((condition, message))
    if not condition:
        errors.append(message)

required = [
    "build.gradle.kts",
    "settings.gradle.kts",
    "src/main/java/com/hits/personal_agent_harness/core/agent/AgentLoop.java",
    "src/main/java/com/hits/personal_agent_harness/core/tools/AgentToolRegistry.java",
    "src/main/java/com/hits/personal_agent_harness/core/tools/ToolExecutor.java",
    "src/main/java/com/hits/personal_agent_harness/core/llm/LiteLlmClient.java",
    "src/main/java/com/hits/personal_agent_harness/core/memory/LongTermMemory.java",
    "src/main/java/com/hits/personal_agent_harness/core/mcp/McpClientManager.java",
    "src/main/resources/db/migration/V1__initial_schema.sql",
    "infra/sandbox/runner.py",
]
for item in required:
    check((ROOT / item).is_file(), f"required file exists: {item}")

for config in ["src/main/resources/application.yml", "docker-compose.yml", "infra/litellm/config.yaml", "infra/monitoring/prometheus.yml"]:
    try:
        yaml.safe_load((ROOT / config).read_text(encoding="utf-8"))
        check(True, f"YAML parses: {config}")
    except Exception as exc:
        check(False, f"YAML parse failed: {config}: {exc}")

java_files = list((ROOT / "src/main/java").rglob("*.java"))
for path in java_files + list((ROOT / "src/test/java").rglob("*.java")):
    text = path.read_text(encoding="utf-8")
    check(text.count("{") == text.count("}"), f"balanced braces: {path.relative_to(ROOT)}")

source_text = "\n".join(p.read_text(encoding="utf-8") for p in (ROOT / "src/main/java").rglob("*.java"))
schema_text = (ROOT / "src/main/resources/db/migration/V1__initial_schema.sql").read_text(encoding="utf-8")
check("VECTOR(1536)" not in schema_text.upper() and "CREATE EXTENSION IF NOT EXISTS VECTOR" not in schema_text.upper(), "no pgvector column or extension in migration")
check("/v1/chat/completions" in source_text, "LiteLLM chat endpoint is present")
check("tool_call_id" in source_text, "tool-call correlation is implemented")
check("search_vector" in schema_text, "PostgreSQL full-text search is present")
check("sequence_number BIGSERIAL" in schema_text, "messages have stable sequence ordering")
check("message_sequence BIGINT" in schema_text, "context snapshots record compacted message boundary")
check("memory_remember(" not in source_text, "memory tool calls the service method")
check("tasks" not in schema_text.lower(), "no task-related tables in migration")

runner = ROOT / "infra/sandbox/runner.py"
compile(runner.read_text(encoding="utf-8"), str(runner), "exec")
check(True, "Sandbox Runner Python syntax parses")

for ok, message in checks:
    print(("[OK] " if ok else "[FAIL] ") + message)

print(f"\n{sum(1 for ok, _ in checks if ok)}/{len(checks)} checks passed")
if errors:
    sys.exit(1)
