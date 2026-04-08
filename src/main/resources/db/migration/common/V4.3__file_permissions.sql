DROP TABLE IF EXISTS file_ldap_group;

CREATE TABLE file_permission_type
(
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,

    created_by VARCHAR(255),
    created_date TIMESTAMP,
    updated_by VARCHAR(255),
    updated_date TIMESTAMP,
    version_id BIGINT
);

INSERT INTO file_permission_type (code, created_by, created_date, version_id)
VALUES
    ('READ', 'SYSTEM', NOW(), 0),
    ('WRITE', 'SYSTEM', NOW(), 0),
    ('OWNER', 'SYSTEM', NOW(), 0)
    ON CONFLICT (code) DO NOTHING;

CREATE TABLE file_permission
(
    id BIGSERIAL PRIMARY KEY,

    file_id BIGINT NOT NULL,
    ldap_group_id BIGINT NOT NULL,
    file_permission_type_id BIGINT NOT NULL,

    is_cross_department BOOLEAN DEFAULT FALSE,

    created_by VARCHAR(255),
    created_date TIMESTAMP,
    updated_by VARCHAR(255),
    updated_date TIMESTAMP,
    version_id BIGINT,

    CONSTRAINT fk_file_permission_file
        FOREIGN KEY (file_id)
            REFERENCES file(id)
            ON DELETE CASCADE,

    CONSTRAINT fk_file_permission_ldap_group
        FOREIGN KEY (ldap_group_id)
            REFERENCES ldap_group(id)
            ON DELETE CASCADE,

    CONSTRAINT fk_file_permission_type
        FOREIGN KEY (file_permission_type_id)
            REFERENCES file_permission_type(id)
);

CREATE INDEX idx_file_permission_file_id
    ON file_permission(file_id);

CREATE INDEX idx_file_permission_ldap_group_id
    ON file_permission(ldap_group_id);

CREATE INDEX idx_file_permission_type_id
    ON file_permission(file_permission_type_id);

CREATE INDEX idx_file_permission_lookup
    ON file_permission(file_id, ldap_group_id);

ALTER TABLE file_permission
    ADD CONSTRAINT uk_file_permission_unique
        UNIQUE (file_id, ldap_group_id, file_permission_type_id);