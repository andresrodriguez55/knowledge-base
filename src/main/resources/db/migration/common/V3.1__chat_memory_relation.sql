CREATE TABLE user_conversation
(
    id            BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    conversation_id VARCHAR(255) NOT NULL,
    title         VARCHAR(255),
    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT
);

CREATE INDEX idx_user_conversation_username_conversationId
    ON user_conversation (username, conversation_id);