CREATE TABLE file
(
    id           BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255),
    path        VARCHAR(1024),
    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT
);

CREATE TABLE ldap_group
(
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    created_by   VARCHAR(255),
    created_date TIMESTAMP,
    updated_by   VARCHAR(255),
    updated_date TIMESTAMP,
    version_id   BIGINT
);

ALTER TABLE ldap_group ADD CONSTRAINT uk_ldap_group_name UNIQUE (name);

CREATE INDEX idx_ldap_group_name ON ldap_group (name);

CREATE TABLE file_ldap_group
(
    file_id BIGINT NOT NULL,
    ldap_group_id    BIGINT NOT NULL,

    PRIMARY KEY (file_id, ldap_group_id),

    CONSTRAINT fk_file_ldap_group_file
        FOREIGN KEY (file_id)
            REFERENCES file (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_file_ldap_group_ldap_group
        FOREIGN KEY (ldap_group_id)
            REFERENCES ldap_group (id)
            ON DELETE CASCADE
);


CREATE INDEX idx_file_ldap_group_file
    ON file_ldap_group (file_id);

CREATE INDEX file_ldap_group_ldap_group
    ON file_ldap_group (ldap_group_id);

