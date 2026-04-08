# HelixOps Engineering Deployment Standards
## Application Delivery, Kubernetes Runtime, and CI/CD Governance
**Document ID:** HEO-PLAT-DEP-001  
**Version:** 1.0  
**Status:** Approved  
**Owner:** Platform Engineering  
**Audience:** Software Engineers, DevOps Engineers, SRE, Tech Leads, Security Engineers

---

# 1. Purpose

This document defines the company-wide standards for deploying software workloads onto the HelixOps platform.

It explains:

- how services and workers are deployed through the shared CI/CD pipeline
- how workloads are delivered into Kubernetes
- what must pass before a deployment is accepted
- what happens after deployment, including health probes and rollout verification
- how a new project must be onboarded
- which Kubernetes resources are required and how they must be written
- the engineering and operational standards every team must follow

These standards are mandatory for all internal and customer-facing workloads deployed to company-managed environments.

---

# 2. Scope

This standard applies to:

- backend APIs
- worker services
- event consumers
- scheduled jobs
- internal admin services
- externally exposed web services
- batch processors
- auxiliary services deployed on the application platform

This standard does not apply to:

- platform-owned infrastructure controllers
- one-off personal namespaces used only for local experiments
- unmanaged external SaaS products

---

# 3. Platform Delivery Model

HelixOps uses a centralized and controlled deployment model.

Engineers do **not** deploy directly to production clusters from local machines. All changes must flow through the company pipeline and GitOps-controlled environment repositories.

## 3.1 High-Level Flow

The standard release path is:

1. engineer pushes code to repository
2. pull request is reviewed and merged into protected branch
3. CI pipeline builds and validates the application
4. container image is produced and pushed to company registry
5. deployment manifests are validated
6. promotion updates the environment configuration repository
7. GitOps controller reconciles desired state into Kubernetes
8. Kubernetes performs the rollout
9. probes, rollout checks, and smoke checks validate runtime health
10. observability tooling begins monitoring the new revision

## 3.2 Deployment Target

The primary runtime target is Kubernetes.

Common workload mappings are:

- `Deployment` for APIs and long-running workers
- `CronJob` for scheduled tasks
- `Job` for one-time controlled execution
- `StatefulSet` only when stateful runtime behavior is required and approved
- `Ingress` for HTTP/HTTPS exposure
- `Service` for stable in-cluster access

---

# 4. Environment Model

The standard environments are:

- `dev`
- `qa`
- `staging`
- `prod`

Promotion order must be:

`dev -> qa -> staging -> prod`

Direct promotion to `prod` is not permitted outside the emergency release process.

## 4.1 Environment Expectations

### dev
Used for active development and integration testing.

### qa
Used for system validation, functional verification, and shared testing.

### staging
Used for production-like verification. Configuration, scaling strategy, ingress behavior, probes, and monitoring should match production as closely as possible.

### prod
Used for live traffic and business operations. Production changes are subject to full policy enforcement, approvals, and runtime monitoring.

---

# 5. Repository Standards

Each deployable application must have a clean and predictable structure.

## 5.1 Required Artifacts

Every deployable repository must contain:

- `README.md`
- `Dockerfile`
- `CODEOWNERS`
- CI pipeline configuration
- application configuration guidance
- deployment manifests or chart references
- service ownership metadata
- runbook link or `RUNBOOK.md`

## 5.2 Required Metadata

Every service must declare:

- service name
- owning team
- workload type
- exposure type
- criticality tier
- runtime language
- supported environments
- contact or on-call group

Example:

```yaml
service:
  name: payment-worker
  ownerTeam: checkout-platform
  workloadType: worker
  runtime: java
  exposure: internal
  tier: tier-2
  environments:
    - dev
    - qa
    - staging
    - prod
	
6. Standard CI/CD Pipeline

All teams must use the shared HelixOps delivery pipeline template. Teams may extend it, but they may not bypass mandatory gates.

6.1 Pipeline Stages

The standard pipeline includes:

source checkout

dependency restore

compile/build

unit tests

static code analysis

secret scan

dependency vulnerability scan

container build

image scan

manifest linting and policy checks

package and publish artifacts

deploy to non-production

smoke checks

approval gates where required

production promotion

post-deploy verification

evidence retention for auditability

6.2 What the Pipeline Produces

The pipeline must produce:

immutable application artifact

immutable container image

version metadata

test reports

scan results

deployment evidence

traceable release identifier

manifest package or environment update

7. How Workers Deploy Through the Existing Pipeline

Workers deploy through the same company pipeline as APIs, but their runtime behavior and validation requirements differ.

7.1 What a Worker Is

A worker is a background process that:

consumes messages from a broker

processes asynchronous tasks

executes long-running business logic

reacts to events

performs internal batch actions

Typical examples:

invoice generation consumer

email dispatch processor

reconciliation worker

document indexing consumer

7.2 Worker Deployment Flow

When a worker change is merged:

source code is built

tests and scans run

a container image is built

image is pushed to the internal registry

Kubernetes manifests for the worker are validated

the environment repository is updated

GitOps reconciles the worker Deployment into the cluster

Kubernetes starts the new worker pods

startup/readiness/liveness probes are evaluated

old worker pods are terminated according to rollout rules

7.3 Where the Worker Deploys

Workers are deployed into Kubernetes as standard company workloads, usually as a Deployment.

They run in the target namespace for the owning domain or team, for example:

checkout-dev

checkout-qa

checkout-staging

checkout-prod

Workers must never be launched as ad hoc pods or from personal scripts in shared environments.

7.4 Special Worker Considerations

Workers must be designed for platform-controlled restarts and rescheduling.

A compliant worker must support:

graceful shutdown

idempotent processing where possible

retry compatibility

dead-letter strategy

safe concurrency

proper offset or acknowledgement handling

termination within configured grace period

If the worker consumes from a queue or stream, rollout behavior must consider:

duplicate delivery

in-flight message handling

lease/visibility timeout

partition rebalance behavior

mixed-version consumer compatibility

8. What Must Pass to Get Through the Pipeline

A deployment must satisfy technical, security, manifest, and operational requirements.

8.1 Build Validation

The application must:

compile successfully

package successfully

produce a deployable artifact

fail fast on build errors

8.2 Testing Requirements

The application must pass:

unit tests

integration tests where defined

contract tests if the service has external consumers or dependencies

smoke tests for deployment verification

Coverage thresholds may vary by service tier, but critical services are expected to maintain strong coverage on business logic.

8.3 Static Analysis

A build is rejected if static analysis finds:

blocker issues

critical vulnerabilities

forbidden APIs or libraries

insecure coding patterns

severe code quality regressions

Examples of blocked findings include:

hardcoded secrets

insecure TLS behavior

disabled certificate validation

unsafe deserialization

command execution without controls

prohibited deprecated platform dependencies

8.4 Secret Scanning

Repositories and artifacts must not contain:

passwords

API keys

tokens

certificates with private keys

kubeconfigs

embedded connection secrets

Any confirmed secret exposure blocks the release.

8.5 Dependency and Image Scanning

Dependencies and images must pass company security thresholds.

Rejection reasons include:

critical known vulnerabilities

unsupported base images

end-of-life runtimes

unsigned or untraceable image sources

non-company-approved registries

8.6 Manifest and Policy Validation

Kubernetes manifests must pass automated policy enforcement.

A pipeline fails if manifests contain problems such as:

missing resource requests or limits

missing probes

mutable image tags like latest

running as root

privileged mode without approval

missing labels

unsupported service types

forbidden annotations

missing security context

invalid namespace targeting

8.7 Operational Readiness

A production deployment must not proceed unless the service has:

health endpoints or equivalent probe support

monitoring

alerting

ownership metadata

rollback guidance

documented runtime expectations

9. What Happens After the Deployment Starts

Once the deployment has been accepted and reconciled into Kubernetes, Kubernetes becomes responsible for rollout and runtime lifecycle.

9.1 Standard Rollout Sequence

For a Deployment, the sequence is typically:

Kubernetes creates a new ReplicaSet

new pods are scheduled on eligible nodes

containers start

startup probes begin

readiness remains false until the application is actually ready

traffic does not route to new pods until readiness passes

old pods remain active while the new pods are validated

once enough new pods are ready, old pods are gradually terminated

monitoring begins evaluating the new revision

rollout is marked successful or failed

9.2 What Happens With Probes
Startup Probe

The startup probe is used for slow-starting applications.

It protects the container from being killed too early by liveness checks during boot.

Typical use cases:

JVM warm-up

framework bootstrapping

cache loading

schema validation

large dependency initialization

Readiness Probe

The readiness probe controls whether the pod can receive traffic.

If readiness fails:

the pod remains running

the pod is not added to service endpoints

ingress or service traffic does not reach it

This protects the system from routing traffic to a half-initialized application.

Liveness Probe

The liveness probe checks whether the process is still healthy enough to keep running.

If liveness fails repeatedly:

Kubernetes restarts the container

This is meant to detect unrecoverable runtime states, not routine downstream dependency issues.

9.3 Rollout Failure Scenarios

A rollout is considered failed if:

pods cannot be scheduled

image pull fails

containers crash repeatedly

startup probe never succeeds

readiness probe never succeeds

progress deadline is exceeded

smoke checks fail

post-deploy monitoring detects severe errors and rollback automation is configured

10. Standards for Kubernetes Resources

All teams must define Kubernetes resources according to company conventions.

11. Deployment YAML Standards

A Deployment is the standard controller for APIs and workers.

11.1 Mandatory Deployment Rules

Each Deployment must define:

explicit replica count or autoscaling model

rolling update strategy

immutable image version

CPU and memory requests

CPU and memory limits

startup, readiness, and liveness probes where applicable

container security context

termination grace period

clear labels and selectors

environment configuration through config and secret references

service account if workload identity is required

11.2 Example Deployment YAML
apiVersion: apps/v1
kind: Deployment
metadata:
  name: payment-worker
  labels:
    app.kubernetes.io/name: payment-worker
    app.kubernetes.io/part-of: checkout-platform
    helixops.io/owner-team: checkout-platform
spec:
  replicas: 2
  revisionHistoryLimit: 5
  progressDeadlineSeconds: 600
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxUnavailable: 0
      maxSurge: 1
  selector:
    matchLabels:
      app.kubernetes.io/name: payment-worker
  template:
    metadata:
      labels:
        app.kubernetes.io/name: payment-worker
        app.kubernetes.io/part-of: checkout-platform
        helixops.io/owner-team: checkout-platform
    spec:
      serviceAccountName: payment-worker
      terminationGracePeriodSeconds: 60
      containers:
        - name: payment-worker
          image: registry.helixops.internal/checkout/payment-worker:1.8.3
          imagePullPolicy: IfNotPresent
          ports:
            - containerPort: 8080
              name: http
          envFrom:
            - configMapRef:
                name: payment-worker-config
          env:
            - name: DB_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: payment-worker-secret
                  key: db-password
          resources:
            requests:
              cpu: "250m"
              memory: "512Mi"
            limits:
              cpu: "1000m"
              memory: "1Gi"
          startupProbe:
            httpGet:
              path: /actuator/health
              port: http
            failureThreshold: 30
            periodSeconds: 10
          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: http
            initialDelaySeconds: 10
            periodSeconds: 10
            timeoutSeconds: 2
            failureThreshold: 3
          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: http
            initialDelaySeconds: 30
            periodSeconds: 20
            timeoutSeconds: 2
            failureThreshold: 3
          securityContext:
            allowPrivilegeEscalation: false
            readOnlyRootFilesystem: true
            runAsNonRoot: true
            runAsUser: 10001
            capabilities:
              drop:
                - ALL
11.3 Deployment Standards

latest image tag is forbidden

one primary container per application pod is preferred

sidecars require justification

root user execution is forbidden

readOnlyRootFilesystem is strongly preferred

resource settings are mandatory

probe configuration is mandatory unless an exception is approved

selectors must match labels precisely

termination behavior must align with application shutdown logic

12. Service YAML Standards

A Service provides stable network identity for pods.

12.1 Service Rules

default type must be ClusterIP

NodePort and direct LoadBalancer require platform approval

service ports must be named

selectors must be stable and precise

only necessary ports may be exposed

12.2 Example Service YAML
apiVersion: v1
kind: Service
metadata:
  name: payment-api
  labels:
    app.kubernetes.io/name: payment-api
spec:
  type: ClusterIP
  selector:
    app.kubernetes.io/name: payment-api
  ports:
    - name: http
      port: 80
      targetPort: http
	  
13. Ingress YAML Standards

An Ingress is required for HTTP/HTTPS workloads that must be reachable outside the cluster or via shared internal routing.

13.1 When Ingress Is Needed

Ingress is required when:

the service is externally reachable

the service is internally reachable through centralized HTTP routing

TLS termination is handled by the ingress controller

path or host-based routing is needed

Ingress is generally not required for internal-only workers.

13.2 Ingress Rules

TLS is mandatory for non-local environments

hostnames must follow company naming conventions

admin endpoints must not be publicly exposed

path rewrites must be reviewed

timeout overrides must be justified

internet-facing ingress requires security review

13.3 Example Ingress YAML
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: payment-api
  annotations:
    kubernetes.io/ingress.class: nginx
    nginx.ingress.kubernetes.io/ssl-redirect: "true"
    nginx.ingress.kubernetes.io/proxy-read-timeout: "60"
spec:
  tls:
    - hosts:
        - payment-api.prod.helixops.internal
      secretName: helixops-prod-tls
  rules:
    - host: payment-api.prod.helixops.internal
      http:
        paths:
          - path: /
            pathType: Prefix
            backend:
              service:
                name: payment-api
                port:
                  number: 80
14. Labeling and Naming Standards

All Kubernetes objects must use standard naming and labeling.

14.1 Naming Rules

Names must be:

lowercase

hyphen-separated

stable

domain-oriented

descriptive

Good examples:

payment-api

payment-worker

catalog-sync-job

Bad examples:

backend-final

worker-new

service-v2-test

myapp123

14.2 Required Labels

All resources must include at least:

metadata:
  labels:
    app.kubernetes.io/name: payment-api
    app.kubernetes.io/instance: payment-api
    app.kubernetes.io/component: backend
    app.kubernetes.io/part-of: checkout-platform
    app.kubernetes.io/managed-by: gitops
    helixops.io/owner-team: checkout-platform
    helixops.io/environment: prod

These labels are used for:

ownership tracking

observability correlation

policy enforcement

inventory reporting

15. New Project Onboarding Standards

When a new project must be deployed, teams must follow the formal onboarding process.

15.1 A New Project Must Not Start With Random YAML Copying

Copying manifests from unrelated services without standardization creates drift and hidden production risk.

Every new project must be onboarded through the approved template and platform review process.

15.2 Required Onboarding Steps

register the service with Platform Engineering

assign owning team and support contact

create repository from approved template

define service metadata

choose workload type

define environment strategy

prepare Dockerfile

integrate with shared CI/CD pipeline

create Kubernetes manifests

define config and secret consumption

define probes

define monitoring and alerts

deploy to non-production

pass readiness review before production

15.3 Minimum Deliverables for a New Project

A new project must provide:

source repository

build configuration

Dockerfile

deployment YAML

service YAML if network access is needed

ingress YAML if HTTP exposure is needed

config and secret strategy

ownership metadata

runbook

baseline dashboard and alerts

16. Configuration and Secret Standards
16.1 ConfigMap Usage

Use ConfigMap for:

non-sensitive application configuration

feature flags that are not secret

endpoint names

tuning parameters

environment-specific non-secret values

Do not use ConfigMap for:

passwords

tokens

private certificates

access keys

16.2 Secret Usage

Secrets must be injected through approved secret management flows.

Secrets must never be:

hardcoded in code

committed in Git

placed inline in manifest YAML as plain values

copied into config maps

Applications must consume secrets through:

Kubernetes Secret references

external secret operator integrations

workload identity plus runtime retrieval where supported

17. Runtime and Operational Standards

A deployment is not complete just because pods are running.

17.1 Required Operational Readiness

Before production, every service must have:

health endpoints

structured logging

metrics

alerting

rollback guidance

ownership defined

runbook available

17.2 Resource Sizing

Every workload must have a realistic initial resource profile.

At minimum, teams must reason about:

expected CPU usage

expected memory usage

startup time

traffic or throughput characteristics

peak behavior

horizontal scaling need

17.3 Graceful Shutdown

Applications must terminate cleanly.

During shutdown, workloads must:

stop taking new traffic or work

finish or safely abort in-flight activity

close connections cleanly

exit within the grace period

This is especially important for workers to avoid duplicate or partial processing.

18. Rollback Standards

Every deployment must have a rollback path.

18.1 Rollback Expectations

Teams must know:

whether the previous image is compatible with current data

whether migrations are reversible

whether feature flags can disable new logic

whether emitted events remain backward compatible

18.2 Rollback Triggers

Rollback may be triggered by:

rollout failure

severe spike in errors

failed smoke checks

business KPI degradation

readiness instability

critical incident declaration

19. Common Reasons Deployments Are Rejected

Typical rejection causes are:

missing CPU/memory settings

no probes

invalid ingress host

forbidden image tag

missing service ownership

container runs as root

no rollback plan for risky change

secret found in repository

failing tests

image vulnerabilities above threshold

incompatible schema migration

worker shutdown behavior not handled

20. Example Standards by Workload Type
20.1 API Service

Must usually include:

Deployment

Service

Ingress if exposed

probes

requests and limits

monitoring

20.2 Worker

Must usually include:

Deployment

config and secret references

probes if health endpoint exists

graceful termination logic

queue/topic processing controls

monitoring for throughput, lag, and errors

20.3 Scheduled Job

Must usually include:

CronJob

concurrency policy

retry/backoff policy

timeout

resource settings

alerting for failed execution

21. Final Company Rules

The following rules are mandatory:

all production deployments must use the shared pipeline

all Kubernetes runtime changes must come from Git-managed desired state

direct manual production changes are prohibited except under emergency controls

every workload must declare ownership

every workload must meet security and policy gates

every workload must be observable

every workload must support safe rollout and rollback

no team may bypass probe, resource, or security standards without approved exception

22. Summary

At HelixOps, deployment is not treated as a simple image push. It is a controlled engineering process that includes:

build quality

security validation

manifest governance

GitOps delivery

Kubernetes rollout safety

runtime health validation

ownership and operational readiness

The objective is not only to get code running, but to ensure that every workload is deployable, supportable, secure, and stable in production.