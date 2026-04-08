INSERT INTO tag (name, created_by, created_date, version_id) VALUES

-- Engineering
('backend', 'SYSTEM', NOW(), 0),
('frontend', 'SYSTEM', NOW(), 0),
('devops', 'SYSTEM', NOW(), 0),
('architecture', 'SYSTEM', NOW(), 0),

-- Documentation
('api', 'SYSTEM', NOW(), 0),
('design', 'SYSTEM', NOW(), 0),
('guidelines', 'SYSTEM', NOW(), 0),
('standards', 'SYSTEM', NOW(), 0),

-- Deployment & Infra
('deployment', 'SYSTEM', NOW(), 0),
('kubernetes', 'SYSTEM', NOW(), 0),
('docker', 'SYSTEM', NOW(), 0),
('aws', 'SYSTEM', NOW(), 0),

-- Security
('security', 'SYSTEM', NOW(), 0),
('authentication', 'SYSTEM', NOW(), 0),
('authorization', 'SYSTEM', NOW(), 0),

-- Data & AI
('rag', 'SYSTEM', NOW(), 0),
('vector-search', 'SYSTEM', NOW(), 0),
('embeddings', 'SYSTEM', NOW(), 0),
('llm', 'SYSTEM', NOW(), 0),

-- Business / Process
('onboarding', 'SYSTEM', NOW(), 0),
('workflow', 'SYSTEM', NOW(), 0),
('policies', 'SYSTEM', NOW(), 0),

-- Debug / Observability
('debugging', 'SYSTEM', NOW(), 0),
('observability', 'SYSTEM', NOW(), 0),
('performance', 'SYSTEM', NOW(), 0),

-- Architecture & Patterns
('microservices', 'SYSTEM', NOW(), 0),
('monolith', 'SYSTEM', NOW(), 0),
('event-driven', 'SYSTEM', NOW(), 0),
('outbox-pattern', 'SYSTEM', NOW(), 0),
('cqrs', 'SYSTEM', NOW(), 0),
('ddd', 'SYSTEM', NOW(), 0),

-- Backend Technologies
('spring-boot', 'SYSTEM', NOW(), 0),
('hibernate', 'SYSTEM', NOW(), 0),
('jpa', 'SYSTEM', NOW(), 0),
('rest-api', 'SYSTEM', NOW(), 0),
('grpc', 'SYSTEM', NOW(), 0),

-- Messaging & Streaming
('kafka', 'SYSTEM', NOW(), 0),
('rabbitmq', 'SYSTEM', NOW(), 0),
('event-streaming', 'SYSTEM', NOW(), 0),
('message-queue', 'SYSTEM', NOW(), 0),

-- Database & Storage
('postgresql', 'SYSTEM', NOW(), 0),
('mysql', 'SYSTEM', NOW(), 0),
('redis', 'SYSTEM', NOW(), 0),
('caching', 'SYSTEM', NOW(), 0),
('indexing', 'SYSTEM', NOW(), 0),

-- Cloud & Infrastructure
('cloud', 'SYSTEM', NOW(), 0),
('infrastructure', 'SYSTEM', NOW(), 0),
('terraform', 'SYSTEM', NOW(), 0),
('helm', 'SYSTEM', NOW(), 0),
('nginx', 'SYSTEM', NOW(), 0),

-- CI/CD & DevOps
('ci-cd', 'SYSTEM', NOW(), 0),
('jenkins', 'SYSTEM', NOW(), 0),
('github-actions', 'SYSTEM', NOW(), 0),
('pipeline', 'SYSTEM', NOW(), 0),
('release', 'SYSTEM', NOW(), 0),

-- Monitoring & Observability
('logging', 'SYSTEM', NOW(), 0),
('metrics', 'SYSTEM', NOW(), 0),
('tracing', 'SYSTEM', NOW(), 0),
('grafana', 'SYSTEM', NOW(), 0),
('prometheus', 'SYSTEM', NOW(), 0),
('alerting', 'SYSTEM', NOW(), 0),

-- Testing
('unit-test', 'SYSTEM', NOW(), 0),
('integration-test', 'SYSTEM', NOW(), 0),
('e2e-test', 'SYSTEM', NOW(), 0),
('mocking', 'SYSTEM', NOW(), 0),
('test-coverage', 'SYSTEM', NOW(), 0),

-- Performance & Reliability
('scalability', 'SYSTEM', NOW(), 0),
('latency', 'SYSTEM', NOW(), 0),
('throughput', 'SYSTEM', NOW(), 0),
('rate-limiting', 'SYSTEM', NOW(), 0),
('resilience', 'SYSTEM', NOW(), 0),
('retry', 'SYSTEM', NOW(), 0),

-- Security (Advanced)
('jwt', 'SYSTEM', NOW(), 0),
('oauth2', 'SYSTEM', NOW(), 0),
('keycloak', 'SYSTEM', NOW(), 0),
('encryption', 'SYSTEM', NOW(), 0),
('data-protection', 'SYSTEM', NOW(), 0),

-- Data & AI Advanced
('pgvector', 'SYSTEM', NOW(), 0),
('similarity-search', 'SYSTEM', NOW(), 0),
('semantic-search', 'SYSTEM', NOW(), 0),
('chunking', 'SYSTEM', NOW(), 0),
('prompt-engineering', 'SYSTEM', NOW(), 0),
('fine-tuning', 'SYSTEM', NOW(), 0),

-- Product / Business
('requirements', 'SYSTEM', NOW(), 0),
('use-cases', 'SYSTEM', NOW(), 0),
('user-stories', 'SYSTEM', NOW(), 0),
('roadmap', 'SYSTEM', NOW(), 0),

-- Internal Knowledge
('how-to', 'SYSTEM', NOW(), 0),
('faq', 'SYSTEM', NOW(), 0),
('troubleshooting', 'SYSTEM', NOW(), 0),
('runbook', 'SYSTEM', NOW(), 0),
('incident', 'SYSTEM', NOW(), 0)

ON CONFLICT (name) DO NOTHING;