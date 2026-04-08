# AsterCloud Engineering Release Standard
## Managed Containers, Serverless Runtimes, and Terraform-Governed Delivery
**Document ID:** AST-REL-PLAT-009  
**Version:** 1.0  
**Status:** Approved  
**Owner:** Cloud Platform Enablement  
**Audience:** Application Engineers, Cloud Engineers, SRE, Security Engineers, Delivery Leads

---

# 1. Purpose

This document defines the mandatory company standard for releasing application workloads onto the AsterCloud platform.

It explains:

- how services, workers, and event-driven components are delivered through the managed release process
- how workloads are provisioned into AWS-managed runtime targets
- what quality, security, and compliance gates must pass before release
- how runtime health is validated after traffic shifts begin
- how new systems are onboarded using approved infrastructure modules
- which cloud resources are required for each workload type
- the operational and engineering rules all teams must follow

These standards apply to all internally developed and customer-facing systems released into company-managed AWS environments.

---

# 2. Scope

This standard applies to:

- public APIs
- private APIs
- background workers
- queue consumers
- Lambda-based event handlers
- scheduled automation jobs
- data processing tasks
- internal web applications
- orchestration flows built on Step Functions

This standard does not apply to:

- manually operated one-off scripts run only in isolated developer accounts
- vendor-managed SaaS products outside company AWS tenancy
- platform control-plane services operated exclusively by Cloud Platform Enablement

---

# 3. Platform Delivery Model

AsterCloud uses a managed cloud deployment model centered on immutable artifacts, Terraform-managed infrastructure, and progressive delivery.

Engineers do **not** log into production hosts or perform runtime changes manually. Production changes must be introduced through reviewed infrastructure definitions and approved release pipelines.

## 3.1 High-Level Flow

The standard release path is:

1. engineer merges a reviewed pull request into the main branch
2. CI compiles, tests, scans, and packages the application
3. a versioned OCI image or Lambda artifact is produced
4. the artifact is signed and published to the company registry or artifact store
5. Terraform plan validation runs against the target environment
6. policy checks validate IAM, networking, secrets, and resource definitions
7. approved release automation applies the infrastructure change
8. the managed runtime launches the new revision
9. traffic shifts gradually using blue/green or weighted rollout rules
10. synthetic checks, health checks, logs, traces, and alarms validate runtime health
11. the release is either completed or automatically rolled back

## 3.2 Deployment Targets

The primary runtime targets are managed AWS services.

Common workload mappings are:

- `Amazon ECS on Fargate` for long-running APIs and queue workers
- `AWS Lambda` for short-lived event-driven processing
- `AWS Step Functions` for orchestrated workflows
- `Amazon EventBridge Scheduler` for scheduled triggers
- `Application Load Balancer` for HTTP services behind ECS
- `Amazon API Gateway` for public or partner-facing APIs
- `Amazon SQS` for decoupled asynchronous work delivery
- `Amazon SNS` or `EventBridge` for event fan-out

Kubernetes manifests are **not** the standard application delivery artifact on this platform.

---

# 4. Environment Model

The standard environments are:

- `sandbox`
- `integration`
- `preprod`
- `prod`

In addition, pull requests may generate temporary **preview environments** when the service classification permits it.

Promotion order must be:

`sandbox -> integration -> preprod -> prod`

Direct release into `prod` is not permitted outside the formal emergency procedure.

## 4.1 Environment Expectations

### sandbox
Used for developer validation, rapid iteration, and module integration.

### integration
Used for system integration, shared testing, queue interactions, and downstream contract verification.

### preprod
Used for production-like verification. Scaling rules, network topology, alarms, secret sources, and rollout strategy should mirror production as closely as practical.

### prod
Used for live traffic and business operations. Full controls, approvals, audit retention, and automated rollback protections apply.

### preview
Ephemeral environment created per change request when justified. Preview environments must be time-bounded, access-controlled, and automatically destroyed after merge or closure.

---

# 5. Repository and Definition Standards

Every deployable system must have a predictable structure and release metadata.

## 5.1 Required Artifacts

Each deployable repository must contain:

- `README.md`
- service run instructions
- build definition
- artifact packaging definition
- Terraform module usage or environment stack reference
- ownership metadata
- operational notes or `RUNBOOK.md`
- interface contract documentation where applicable
- release notes process description

## 5.2 Required Metadata

Every service must declare:

- service name
- owning team
- service tier
- workload category
- exposure pattern
- runtime type
- data classification
- supported environments
- escalation contact
- recovery priority

Example:

```yaml
service:
  name: invoice-orchestrator
  ownerTeam: finance-platform
  workloadCategory: step-function-backed-api
  runtime: nodejs
  exposure: private
  dataClassification: confidential
  tier: tier-1
  recoveryPriority: high
  environments:
    - sandbox
    - integration
    - preprod
    - prod
```

## 5.3 Branching and Release Methodology

AsterCloud follows trunk-based delivery by default.

Long-lived release branches are discouraged unless a regulatory or operational exception has been approved.

Expected development characteristics are:

- short-lived feature branches
- small pull requests
- signed commits where required
- feature flags for incomplete behavior
- frequent merges to the main branch
- automated promotion based on release eligibility

---

# 6. Standard CI/CD and Provisioning Pipeline

All teams must use the approved release pipeline pattern. Teams may extend it, but they may not remove mandatory gates.

## 6.1 Standard Pipeline Stages

The standard pipeline includes:

source checkout

runtime dependency restore

application build

unit tests

integration tests

contract verification where applicable

static code analysis

secret detection

software composition analysis

SBOM generation

artifact signing

container or bundle publication

Terraform formatting and validation

Terraform plan generation

policy-as-code checks

non-production apply

synthetic verification

approval gates where required

production apply with progressive traffic shift

post-release verification and audit evidence retention

## 6.2 What the Pipeline Produces

The pipeline must produce:

- immutable deployable artifact
- signed image or signed Lambda bundle
- version manifest
- SBOM
- test reports
- scan reports
- Terraform plan evidence
- release identifier
- rollout evidence
- audit trail for approvals and changes

---

# 7. How Workers and Event Consumers Deploy

Workers are first-class workloads on the platform, but their deployment and runtime expectations differ from request/response APIs.

## 7.1 What a Worker Is

A worker is a component that:

- consumes messages from SQS or streaming sources
- processes asynchronous business actions
- runs long-lived background logic in ECS
- executes short event handlers in Lambda
- performs reconciliation or enrichment flows

Typical examples:

- payment settlement processor
- image transformation worker
- webhook retry consumer
- invoice generation task runner
- event projection updater

## 7.2 Worker Release Flow

When a worker change is merged:

application code is built

tests and scans run

a versioned artifact is published

Terraform changes for the worker service, queue binding, alarms, and scaling policy are validated

a non-production apply provisions or updates the worker runtime

ECS tasks or Lambda aliases are updated

queue depth alarms, error alarms, and synthetic checks validate the new revision

traffic or event routing completes only after health rules pass

## 7.3 Where the Worker Runs

Workers normally run as one of the following:

- ECS Fargate service polling SQS
- ECS Fargate service consuming from Kafka through managed connectors or private networking
- Lambda subscribed to SQS, SNS, or EventBridge
- Step Functions task invoking Lambda or ECS tasks for controlled workflow execution

Workers must never be operated from personal shells in shared AWS accounts.

## 7.4 Special Worker Considerations

A compliant worker must support:

- idempotency or deduplication strategy
- visibility timeout awareness
- dead-letter queue strategy
- poison-message handling
- bounded retry behavior
- graceful task shutdown
- safe concurrency
- explicit partial-failure rules
- schema compatibility for inbound events

If the worker consumes from SQS or an event bus, rollout planning must consider:

- duplicate delivery
- in-flight task interruption
- visibility timeout exhaustion
- partial batch failure behavior
- ordered versus unordered delivery guarantees
- mixed-version event processing compatibility

---

# 8. What Must Pass Before Release

A release must satisfy technical, security, infrastructure, and operational requirements.

## 8.1 Build Validation

The application must:

- compile or package successfully
- produce a deployable artifact
- fail fast on build errors
- publish traceable version metadata

## 8.2 Testing Requirements

The application must pass:

- unit tests
- integration tests where defined
- contract verification for dependent integrations where applicable
- synthetic release checks
- smoke tests for exposed endpoints or queue processing paths

Higher-tier services are expected to maintain stronger coverage around critical business logic and failure paths.

## 8.3 Static Analysis and Quality Checks

A release is rejected if analysis finds:

- blocker issues
- critical code vulnerabilities
- insecure deserialization or unsafe runtime execution
- prohibited dependencies
- policy-violating infrastructure changes
- severe quality regression beyond approved thresholds

## 8.4 Secret Detection

Repositories, artifacts, and plans must not contain:

- plaintext passwords
- long-lived access keys
- tokens
- embedded certificates with private keys
- copied secrets in tfvars or shell scripts
- private connection material committed into source control

Any confirmed secret exposure blocks the release.

## 8.5 Dependency, Artifact, and Base Image Controls

Rejection reasons include:

- critical known vulnerabilities
- end-of-life runtimes
- unsigned artifacts
- unapproved public base images
- missing SBOM
- missing provenance evidence

## 8.6 Terraform and Policy Validation

Infrastructure changes must pass automated governance checks.

A pipeline fails if definitions contain issues such as:

- overly broad IAM permissions
- public network exposure without approval
- missing encryption settings
- missing log retention configuration
- missing alarms for critical services
- missing autoscaling boundaries
- unsupported instance or storage classes
- untagged resources
- secrets defined inline in Terraform
- cross-environment references that violate isolation rules

## 8.7 Operational Readiness

A production release must not proceed unless the service has:

- health endpoints or equivalent health signals
- dashboards
- alarms
- ownership metadata
- rollback guidance
- logging and tracing enabled
- runtime expectations documented

---

# 9. What Happens After Release Begins

Once the infrastructure change is applied, the managed AWS runtime becomes responsible for instantiating and shifting execution to the new revision.

## 9.1 Standard ECS Blue/Green Sequence

For an ECS service, the sequence is typically:

1. a new task set is created
2. replacement tasks start on Fargate
3. target group health checks begin
4. tasks must become healthy before traffic shift continues
5. a small percentage of traffic is routed to the new task set
6. alarms, latency, and error budgets are evaluated
7. traffic increases in controlled increments
8. the old task set remains available until cutover is complete
9. the old revision is drained and terminated after success
10. rollback is triggered automatically if health rules fail

## 9.2 Standard Lambda Deployment Sequence

For a Lambda release with aliases, the sequence is typically:

1. a new function version is published
2. the release alias shifts a small weight to the new version
3. invocation errors, duration, throttles, and downstream failures are evaluated
4. weighted traffic increases gradually
5. the alias moves fully to the new version if checks pass
6. the alias reverts if alarms breach defined thresholds

## 9.3 Health and Failure Signals

The platform uses multiple health mechanisms rather than Kubernetes probes.

Typical signals include:

- Application Load Balancer target health
- API Gateway integration success metrics
- Lambda error rate and duration alarms
- ECS container exit codes
- synthetic user journeys
- queue age and backlog alarms
- business KPI alarms for critical flows

## 9.4 Rollout Failure Scenarios

A rollout is considered failed if:

- ECS tasks do not become healthy
- Lambda error rate exceeds threshold during weighted shift
- target registration fails
- container startup exits repeatedly
- synthetic checks fail
- latency or saturation alarms breach rollback thresholds
- event processing error rate rises above service tolerance

---

# 10. Standards for Infrastructure Definitions

All teams must define runtime resources using approved Terraform modules and company tagging conventions.

## 10.1 Mandatory Infrastructure Rules

Each workload definition must declare:

- environment
- owner team
- runtime type
- deployment strategy
- CPU and memory profile where applicable
- concurrency or scaling limits
- logging destination
- alarms
- secret sources
- network placement
- least-privilege IAM role
- rollback-safe deployment configuration

## 10.2 Example ECS Service Terraform

```hcl
module "payment_worker" {
  source = "git::ssh://git.company.example/platform-modules/ecs-service.git//service?ref=v4.2.1"

  service_name        = "payment-worker"
  environment         = "prod"
  owning_team         = "checkout-platform"
  container_image     = "123456789012.dkr.ecr.eu-west-1.amazonaws.com/payment-worker:2026.04.07-3"
  cpu                 = 512
  memory              = 1024
  desired_count       = 2
  deployment_strategy = "blue_green"

  command = ["node", "dist/worker.js"]

  environment_variables = {
    NODE_ENV      = "production"
    QUEUE_NAME    = "payment-work-prod"
    LOG_LEVEL     = "info"
  }

  secret_arns = {
    DB_PASSWORD = aws_secretsmanager_secret.payment_db.arn
  }

  subnet_ids         = data.aws_subnets.private.ids
  security_group_ids = [aws_security_group.payment_worker.id]
  target_sqs_queues  = [aws_sqs_queue.payment_work.id]

  autoscaling = {
    min_capacity = 2
    max_capacity = 10
    metric       = "sqs_backlog_per_task"
    target_value = 25
  }

  alarms_enabled = true
  xray_enabled   = true
  tags = {
    cost_center = "fin-042"
    tier        = "tier-2"
  }
}
```

## 10.3 Infrastructure Definition Standards

- mutable artifact references are forbidden
- unbounded scaling is forbidden
- wildcard IAM permissions are forbidden unless explicitly approved
- direct public subnet placement for application tasks is forbidden by default
- encryption at rest and in transit is mandatory where supported
- manual console-created dependencies are forbidden for production workloads
- all resources must be tagged for ownership, environment, cost, and compliance

---

# 11. Traffic Entry and Networking Standards

AsterCloud uses managed entry points and private networking rather than cluster ingress manifests.

## 11.1 Standard Traffic Entry Points

Typical exposure patterns are:

- `API Gateway` for public APIs, partner APIs, and request governance
- `Application Load Balancer` for internal or external ECS-hosted web applications
- `CloudFront` in front of approved internet-facing entry points when caching, WAF, or edge termination is needed
- private VPC endpoints or service discovery for internal service-to-service access

## 11.2 Network Rules

- internet-facing services require security review
- TLS is mandatory outside sandbox
- private services must stay on private subnets unless an exception exists
- WAF must be attached for approved public classes of service
- security group rules must be minimal and explicit
- database access must originate only from approved runtime identities and network boundaries

## 11.3 Example API Exposure Requirements

A public ECS-backed API normally requires:

- API Gateway or ALB
- TLS certificate from approved certificate management flow
- WAF policy when required
- access logs
- request metrics
- alarm thresholds for 4xx and 5xx spikes

---

# 12. Naming and Tagging Standards

All cloud resources must use standard naming and tagging conventions.

## 12.1 Naming Rules

Names must be:

- lowercase where the service allows it
- stable
- descriptive
- domain-oriented
- environment-qualified where necessary

Good examples:

- payment-api-prod
- invoice-worker-preprod
- customer-sync-scheduler

Bad examples:

- new-service-final
- temp-worker-2
- app123

## 12.2 Required Tags

All resources must include at least:

- `Name`
- `environment`
- `owner_team`
- `managed_by`
- `service`
- `tier`
- `data_classification`
- `cost_center`

These tags are used for:

- ownership tracking
- incident routing
- compliance reporting
- cost allocation
- operational inventory

---

# 13. IAM and Identity Standards

Identity is a primary control plane concern on AsterCloud.

## 13.1 IAM Rules

Each workload must use a dedicated runtime role with least privilege.

The following are mandatory:

- separate build identity and runtime identity
- no shared administrator roles for applications
- resource-scoped permissions wherever possible
- explicit deny boundaries where required by policy
- role assumptions only through approved trust relationships

## 13.2 Prohibited Identity Patterns

The following are forbidden unless exception-approved:

- long-lived static AWS keys inside application runtime
- shared cross-team execution roles
- wildcard permissions across all secrets, queues, or storage buckets
- manual console-generated credentials used in production

---

# 14. New System Onboarding Standards

New systems must be onboarded through the approved cloud platform process.

## 14.1 A New System Must Not Start With Copy-Pasted Cloud Resources

Copying unrelated Terraform from existing services without understanding module boundaries, IAM implications, and alarm coverage introduces drift and production risk.

Each new system must be onboarded through approved modules and architecture review.

## 14.2 Required Onboarding Steps

- register the service with Cloud Platform Enablement
- assign owning team and escalation path
- choose workload type
- classify data sensitivity and availability tier
- define exposure model
- create repository from approved template
- integrate with standard pipeline
- select approved Terraform modules
- define secret consumption method
- define logging, tracing, and alarms
- deploy to non-production
- pass readiness review before production

## 14.3 Minimum Deliverables for a New System

A new system must provide:

- source repository
- build configuration
- artifact packaging definition
- Terraform stack or module instantiation
- runtime alarms
- dashboard link
- runbook
- ownership metadata
- rollback notes
- dependency inventory

---

# 15. Configuration and Secret Standards

## 15.1 Configuration Usage

Use approved configuration systems for:

- non-sensitive runtime settings
- environment-specific values
- feature flag references
- endpoint discovery settings
- queue names and topic bindings

Typical approved stores include:

- SSM Parameter Store for low-sensitivity structured configuration
- application configuration files generated at build or deploy time
- centralized feature flag services where approved

## 15.2 Secret Usage

Secrets must be delivered through approved secret management systems.

Secrets must never be:

- hardcoded in source code
- committed into Git
- stored inline in Terraform variables files
- copied into plain environment files for production release

Applications must consume secrets through approved mechanisms such as:

- AWS Secrets Manager
- Vault integrations
- runtime identity plus short-lived secret retrieval

---

# 16. Runtime and Operational Standards

A release is not considered complete just because compute resources are running.

## 16.1 Required Operational Readiness

Before production, every workload must have:

- structured logging
- metrics
- traces where the runtime supports them
- dashboards
- actionable alarms
- ownership metadata
- runbook
- documented dependency and failure assumptions

## 16.2 Resource and Scaling Planning

Every workload must define a realistic initial operating profile.

Teams must reason about:

- expected request volume or event throughput
- memory and CPU profile
- cold start or startup characteristics
- concurrency behavior
- scaling ceilings
- downstream service bottlenecks
- retry amplification risks

## 16.3 Graceful Degradation and Shutdown

Applications must support safe degradation and controlled shutdown.

During shutdown or release transitions, workloads must:

- stop accepting new work when appropriate
- complete or safely abandon in-flight work
- release connections cleanly
- emit useful diagnostic signals
- avoid duplicate side effects where possible

This is especially critical for queue-driven workers and orchestrated workflows.

---

# 17. Rollback Standards

Every release must have a rollback path.

## 17.1 Rollback Expectations

Teams must know:

- whether the previous artifact remains compatible with the current database shape
- whether queue consumers can process new and old events safely
- whether feature flags can disable risky behavior
- whether IAM or infrastructure changes introduce rollback constraints
- whether external contracts remain backward compatible

## 17.2 Rollback Triggers

Rollback may be triggered by:

- failed weighted deployment checks
- severe error spikes
- failed synthetic tests
- unacceptable latency regression
- queue backlog explosion
- business KPI degradation
- critical incident declaration

---

# 18. Common Reasons Releases Are Rejected

Typical rejection causes are:

- missing alarms
- missing tags
- overly broad IAM permissions
- no rollback notes for risky change
- unapproved public exposure
- secrets committed into source control
- failing tests
- critical vulnerabilities
- missing SBOM or unsigned artifact
- no queue redrive strategy for worker
- no timeout or concurrency control for serverless function

---

# 19. Example Standards by Workload Type

## 19.1 Public API

Must usually include:

- API Gateway or ALB
- runtime service or Lambda
- logs and metrics
- alarms
- authentication and authorization controls
- rollback-safe deployment configuration

## 19.2 Queue Worker

Must usually include:

- ECS service or Lambda binding
- queue and dead-letter queue
- backlog and failure alarms
- idempotency strategy
- concurrency controls
- graceful shutdown logic

## 19.3 Scheduled Automation

Must usually include:

- EventBridge schedule
- target runtime definition
- retry rules
- timeout settings
- failure alarm
- ownership metadata

## 19.4 Orchestrated Workflow

Must usually include:

- Step Functions state machine
- task timeouts
- retry and catch rules
- compensation logic where required
- execution visibility and alarms

---

# 20. Final Company Rules

The following rules are mandatory:

- all production changes must pass through the approved release pipeline
- all infrastructure changes must be reviewable and traceable in source control
- manual production console changes are prohibited except under emergency controls
- every workload must declare ownership
- every workload must satisfy security, identity, and policy gates
- every workload must be observable
- every workload must support safe release and rollback
- no team may bypass IAM, encryption, tagging, logging, or alarm standards without approved exception

---

# 21. Summary

At AsterCloud, release is not treated as a simple artifact upload. It is a controlled cloud engineering process that combines:

- build quality
- signed artifacts
- infrastructure governance
- progressive delivery
- managed runtime health validation
- observability and alarms
- ownership and operational readiness

The goal is not only to launch code, but to ensure that every service is secure, reviewable, recoverable, and stable under production conditions.