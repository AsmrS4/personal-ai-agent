CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE workspaces (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    name VARCHAR(255) NOT NULL,
    root_path TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE conversations (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    workspace_id UUID NOT NULL REFERENCES workspaces(id),
    title VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE channel_accounts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    channel VARCHAR(30) NOT NULL,
    external_id VARCHAR(255) NOT NULL,
    active_conversation_id UUID REFERENCES conversations(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(channel, external_id)
);

CREATE TABLE messages (
    id UUID PRIMARY KEY,
    conversation_id UUID NOT NULL REFERENCES conversations(id),
    execution_id UUID NOT NULL,
    role VARCHAR(30) NOT NULL,
    content TEXT,
    metadata JSONB NOT NULL,
    sequence_number BIGSERIAL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_messages_conversation ON messages(conversation_id, sequence_number);
CREATE INDEX idx_messages_execution ON messages(execution_id);

CREATE TABLE tool_executions (
    id UUID PRIMARY KEY,
    conversation_id UUID NOT NULL REFERENCES conversations(id),
    execution_id UUID NOT NULL,
    tool_call_id VARCHAR(255) NOT NULL,
    tool_name VARCHAR(255) NOT NULL,
    status VARCHAR(40) NOT NULL,
    output TEXT,
    duration_ms BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(execution_id, tool_call_id)
);

CREATE TABLE context_snapshots (
    id UUID PRIMARY KEY,
    conversation_id UUID NOT NULL REFERENCES conversations(id),
    execution_id UUID NOT NULL,
    summary TEXT NOT NULL,
    message_sequence BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_context_snapshots_conversation
    ON context_snapshots(conversation_id, created_at DESC);

CREATE TABLE llm_usage (
    id UUID PRIMARY KEY,
    conversation_id UUID NOT NULL REFERENCES conversations(id),
    execution_id UUID NOT NULL,
    model VARCHAR(255),
    input_tokens BIGINT NOT NULL,
    output_tokens BIGINT NOT NULL,
    total_tokens BIGINT NOT NULL,
    estimated_cost NUMERIC(14, 8),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_llm_usage_conversation ON llm_usage(conversation_id, created_at);

CREATE TABLE memory_items (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    workspace_id UUID REFERENCES workspaces(id),
    category VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

ALTER TABLE memory_items
ADD COLUMN search_vector TSVECTOR
GENERATED ALWAYS AS (
    to_tsvector('simple', coalesce(content, ''))
) STORED;
CREATE INDEX idx_memory_search ON memory_items USING GIN(search_vector);
CREATE INDEX idx_memory_user ON memory_items(user_id);
CREATE INDEX idx_memory_workspace ON memory_items(workspace_id);

CREATE TABLE telegram_updates (
    update_id BIGINT PRIMARY KEY,
    processed_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE telegram_link_codes (
    code VARCHAR(32) PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    conversation_id UUID NOT NULL REFERENCES conversations(id),
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
