CREATE TABLE refresh_token(
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(150) NOT NULL,
    token VARCHAR(300) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL,
    replaced_by_id BIGINT,

    created_by VARCHAR(255),
    created_date TIMESTAMP,
    updated_by VARCHAR(255),
    updated_date TIMESTAMP,
    version_id BIGINT,

    CONSTRAINT fk_refresh_token_refresh_token
        FOREIGN KEY (replaced_by_id)
            REFERENCES refresh_token(id)
                ON DELETE CASCADE
);