CREATE TABLE tag (
                     id BIGSERIAL PRIMARY KEY,
                     name VARCHAR(255) NOT NULL UNIQUE,

                     created_by VARCHAR(255),
                     created_date TIMESTAMP,
                     updated_by VARCHAR(255),
                     updated_date TIMESTAMP,
                     version_id BIGINT
);

CREATE TABLE file_tag (
                          file_id BIGINT NOT NULL,
                          tag_id BIGINT NOT NULL,

                          PRIMARY KEY (file_id, tag_id),

                          CONSTRAINT fk_file_tag_file
                              FOREIGN KEY (file_id)
                                  REFERENCES file(id)
                                  ON DELETE CASCADE,

                          CONSTRAINT fk_file_tag_tag
                              FOREIGN KEY (tag_id)
                                  REFERENCES tag(id)
                                  ON DELETE CASCADE
);

CREATE INDEX idx_file_tag_file_id ON file_tag(file_id);
CREATE INDEX idx_file_tag_tag_id ON file_tag(tag_id);
CREATE INDEX idx_tag_name ON tag(name);