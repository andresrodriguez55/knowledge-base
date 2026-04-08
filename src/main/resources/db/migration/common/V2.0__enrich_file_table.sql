CREATE TABLE file_extension
(
    id           BIGSERIAL PRIMARY KEY,
    code         VARCHAR(10) NOT NULL,
    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT
);

ALTER TABLE file_extension ADD CONSTRAINT uk_file_extension_code UNIQUE (code);


CREATE TABLE file_status
(
    id           BIGSERIAL PRIMARY KEY,
    code         VARCHAR(30) NOT NULL,
    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT
);

ALTER TABLE file_status ADD CONSTRAINT uk_file_status_code UNIQUE (code);


ALTER TABLE file ADD COLUMN size BIGINT;

ALTER TABLE file ADD COLUMN file_extension_id BIGINT;

ALTER TABLE file ADD COLUMN file_status_id BIGINT;


ALTER TABLE file
    ADD CONSTRAINT fk_file_extension
        FOREIGN KEY (file_extension_id)
            REFERENCES file_extension (id);

ALTER TABLE file
    ADD CONSTRAINT fk_file_status
        FOREIGN KEY (file_status_id)
            REFERENCES file_status (id);

CREATE INDEX idx_file_extension_id
    ON file (file_extension_id);

CREATE INDEX idx_file_status_id
    ON file (file_status_id);