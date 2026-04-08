CREATE TABLE storage_object_provider
(
    id           BIGSERIAL PRIMARY KEY,
    code         VARCHAR(50) NOT NULL UNIQUE,
    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT
);


CREATE TABLE storage_object
(
    id           BIGSERIAL PRIMARY KEY,
    bucket       VARCHAR(255) NOT NULL,
    object_key   VARCHAR(512) NOT NULL,

    storage_object_provider_id BIGINT NOT NULL,

    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT,

    CONSTRAINT fk_storage_object_provider
        FOREIGN KEY (storage_object_provider_id)
            REFERENCES storage_object_provider (id)
);

CREATE INDEX idx_storage_object_provider_id
    ON storage_object (storage_object_provider_id);


ALTER TABLE file
    ADD COLUMN storage_object_id BIGINT;

ALTER TABLE file
    ADD CONSTRAINT fk_file_storage_object
        FOREIGN KEY (storage_object_id)
            REFERENCES storage_object (id);

CREATE INDEX idx_file_storage_object_id
    ON file (storage_object_id);


INSERT INTO storage_object_provider (
    code,
    created_by,
    created_date,
    updated_by,
    updated_date,
    version_id
)
VALUES
    ('SEAWEEDFS', 'SYSTEM', NOW(), 'SYSTEM', NOW(), 0)
    ON CONFLICT (code) DO NOTHING;