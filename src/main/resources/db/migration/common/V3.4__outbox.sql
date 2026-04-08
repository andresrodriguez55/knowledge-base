CREATE TABLE outbox
(
    id           BIGSERIAL PRIMARY KEY,
    aggregate_id BIGINT       NOT NULL,
    message_type VARCHAR(255) NOT NULL,
    payload      TEXT         NOT NULL,
    status       VARCHAR(50) NOT NULL,
    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT
);