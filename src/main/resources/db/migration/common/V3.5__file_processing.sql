ALTER TABLE file
    ADD COLUMN total_chunks INT,
ADD COLUMN processed_chunks INT;

CREATE TABLE file_chunk_status
(
    id           BIGSERIAL PRIMARY KEY,
    code         VARCHAR(50) NOT NULL UNIQUE,
    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT
);

CREATE TABLE file_chunk
(
    id                   BIGSERIAL PRIMARY KEY,
    file_id              BIGINT  NOT NULL,
    content              TEXT,
    vector_id            VARCHAR(255),
    file_chunk_status_id BIGINT,
    created_by           VARCHAR(255),
    created_date         TIMESTAMP,
    updated_by           VARCHAR(255),
    updated_date         TIMESTAMP,
    version_id           BIGINT,

    CONSTRAINT fk_file_chunk_file
        FOREIGN KEY (file_id)
            REFERENCES file (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_file_chunk_status
        FOREIGN KEY (file_chunk_status_id)
            REFERENCES file_chunk_status (id)
);

CREATE INDEX idx_file_chunk_file_id ON file_chunk(file_id);
CREATE INDEX idx_file_chunk_status_id ON file_chunk(file_chunk_status_id);

INSERT INTO file_chunk_status (code)
VALUES
    ('PENDING'),
    ('PROCESSED');