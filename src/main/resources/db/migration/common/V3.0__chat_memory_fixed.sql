CREATE TABLE spring_ai_chat_memory
(
    id              BIGSERIAL PRIMARY KEY,
    conversation_id VARCHAR(255),
    content         TEXT,
    type            VARCHAR(50),
    "timestamp"     TIMESTAMP
);

CREATE INDEX idx_spring_ai_chat_memory_conversation_id
    ON spring_ai_chat_memory (conversation_id);