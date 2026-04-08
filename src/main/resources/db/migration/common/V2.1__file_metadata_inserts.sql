INSERT INTO file_extension (
    code,
    created_by,
    created_date,
    updated_by,
    updated_date,
    version_id
)
VALUES
    ('md',   'SYSTEM', NOW(), 'SYSTEM', NOW(), 0),
    ('odt',   'SYSTEM', NOW(), 'SYSTEM', NOW(), 0),
    ('pdf',  'SYSTEM', NOW(), 'SYSTEM', NOW(), 0),
    ('txt',  'SYSTEM', NOW(), 'SYSTEM', NOW(), 0),
    ('docx', 'SYSTEM', NOW(), 'SYSTEM', NOW(), 0),
    ('pptx', 'SYSTEM', NOW(), 'SYSTEM', NOW(), 0)
    ON CONFLICT (code) DO NOTHING;


INSERT INTO file_status (
    code,
    created_by,
    created_date,
    updated_by,
    updated_date,
    version_id
)
VALUES
    ('UPLOADED',   'SYSTEM', NOW(), 'SYSTEM', NOW(), 0),
    ('PROCESSING', 'SYSTEM', NOW(), 'SYSTEM', NOW(), 0),
    ('COMPLETED',  'SYSTEM', NOW(), 'SYSTEM', NOW(), 0),
    ('FAILED',     'SYSTEM', NOW(), 'SYSTEM', NOW(), 0)
    ON CONFLICT (code) DO NOTHING;