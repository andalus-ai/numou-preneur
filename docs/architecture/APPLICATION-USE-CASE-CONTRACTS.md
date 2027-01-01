# Application Use-Case, Authorization and Concurrency Contracts

**Status:** Design specification; implementation remains gated by the M3.7 cross-capability release and owner-approval requirements.

This document defines the application boundary that will orchestrate the approved hybrid domain model. It is deliberately technology- and transport-neutral. It does not define Java interfaces, HTTP DTOs, persistence schemas, event envelopes, or dependencies on unreleased upstream artifacts.

## 1. Scope and governing model

Preneur has two independently versioned aggregate families:

- **ProfessionalClaims** — subject-global skills, career experiences and professional assertions.
- **ProfessionalPresentation** — tenant-local display name, headline, biography, descriptive roles, optional entrepreneur/investor/advisor sections and visibility preference.

The application must preserve that separation. A tenant-local presentation does not grant its tenant authority over global claims. A subject's profile role or assertion is descriptive data, not authorization, employment, legal representation, partner appointment, investor qualification, proof of funds, or a contractual commitment.

The application layer is the policy orchestration boundary between inbound adapters, the framework-free domain, repositories, and approved public capability contracts. Domain aggregates must not call external capabilities.

## 2. Inbound use-case catalogue

The following are use-case responsibilities, not finalized public APIs.

### 2.1 Claims use cases

- Create the subject-global claims aggregate for a canonical subject, subject to uniqueness and an approved subject-owner policy.
- Read claims only after the caller's authority to access subject-global information has been established.
- Add, revise or remove skills and career experiences according to domain lifecycle and retention policy.
- Add a new professional assertion in DECLARED state.
- Submit an assertion for review; record a review decision only when the trusted actor has the required review authority.
- Revoke an assertion through its permitted lifecycle transition. Expiry remains time-derived by the domain and is not a write-side status mutation.
- Archive or restore claims independently of every tenant presentation.

A profile subject may make self-declared claims, but self-declaration must never imply verification. Review authority is an application policy decision based on trusted actor context and a separately defined reviewer policy—not a field in the profile or command.

### 2.2 Presentation use cases

- Create a presentation for a canonical subject within a tenant resolved from trusted execution context.
- Read a presentation only within its tenant/resource authorization boundary.
- Update presentation fields, descriptive roles and optional sections.
- Change visibility/discovery preferences without treating those preferences as access-control grants.
- Archive or restore one tenant's presentation without changing global claims or another tenant's presentation.

Tenant-local presentation operations must never accept a request-body tenant identifier as proof of tenant ownership. The repository lookup must include the trusted tenant scope; a guessed presentation ID alone must not permit cross-tenant access.

### 2.3 Evidence use cases

- Request creation or association of an evidence link through a Document-owned application contract.
- Read, replace, revoke or remove an evidence relationship only through Document's authorized lifecycle and policy.
- Retain only approved opaque Document references in Preneur if and when the released contract defines their semantics.

Preneur must not upload, store, scan, version, authorize, or serve document bytes itself. Evidence remains tenant-scoped even when the related professional claim is subject-global. Visibility of the claim or presentation does not confer access to its evidence.

### 2.4 Migration use cases

Migration is a privileged operational use-case family, separate from ordinary profile commands. It must resolve canonical subject and trusted tenant ownership from authoritative sources, allocate or reuse stable destination IDs, apply conservative claims reconciliation, and record a durable source-to-target ledger. Ambiguous ownership or conflicting global snapshots are quarantined, never guessed or silently merged.

The pure legacy split mapper is not a migration coordinator and must not be promoted into one by adding hidden I/O or policy.

## 3. Command and query separation

Commands request a state transition and must identify the target aggregate and expected revision. Queries return authorized snapshots or purpose-limited projections and must not mutate aggregates, refresh timestamps, or increment revisions.

Application command inputs may contain business data and concurrency metadata, but must not treat caller-supplied principal IDs, actor IDs, tenant IDs, roles, permissions, subject bindings, or reviewer flags as trusted facts.

The trusted execution context is resolved independently by the inbound/application boundary using released Security and Tenancy contracts. The context is then passed as verified policy input to the use case; it is not copied into the domain aggregate.

Query paths must authorize before disclosing whether a private subject, presentation, assertion, or evidence link exists. Avoid existence leaks through different error messages, timing-sensitive behavior, pagination totals, search suggestions, and conflict responses.

## 4. Trusted actor, tenant and subject resolution

### Interactive requests

- Resolve the authenticated principal and tenant from the approved Security request-context contract.
- Resolve canonical subject references through Identity-owned contracts.
- Verify any principal-to-subject association through the supported Security/Identity boundary.
- Treat that association as a relationship fact only; separately authorize the requested operation and resource.
- Resolve tenant membership through Core/Tenancy where required, but do not treat membership as resource authorization.
- Never equate canonical subject UUID, principal ID, legacy user ID, Tenancy UserRef, or actor ID because their representations happen to match.

### Background, scheduled and service execution

Security's current documented model distinguishes explicit `HUMAN`, `SERVICE` and `PLATFORM` principal kinds. Preneur must preserve those distinctions and must not infer actor kind from empty tenant memberships.

- **HUMAN:** interactive requests use the verified request principal context and human tenant-membership resolution. A missing request context fails closed.
- **SERVICE:** non-HTTP workloads use Security's separate service execution identity verification and service authorization path. The ingress selects expected tenant and audience from trusted server-side configuration; the verifier checks the opaque credential, tenant, audience and validity interval. The verified workload identity is not human membership and its scopes are not human roles.
- **PLATFORM:** treat as a distinct, explicitly trusted actor mode. A platform kind is not an authorization grant; Preneur must not infer platform authority from empty memberships or a caller-controlled token field.

Security's source tree documents a service-principal registration domain/SPI and a PostgreSQL persistence adapter. These are useful foundations, but they do not by themselves establish production workload access. The Security readiness guidance still requires a concrete trusted verifier, authoritative registration/policy evaluation, resource-owner checks, durable structured decision evidence, and ingress-specific integration tests. Do not assume those gates are complete merely because the domain and persistence modules exist.

The request-scoped `VerifiedPrincipalContext` must not be fabricated, persisted and replayed as a background actor, or assumed to exist for detached work. Do not route SERVICE actors through human `AccessRequest`, human `PolicyPort`, tenant memberships or role mappings. If the required verifier, service policy or audit boundary is unavailable, the use case is unavailable and fails closed.

### Untrusted inputs

A command's subject reference identifies the requested resource; it does not prove the caller owns or represents that subject. A tenant selector may be accepted only as a routing hint if policy permits, and must be matched against verified context before any data access. Caller-supplied reviewer or administrator booleans are never authority.

## 5. Authorization and privacy decision sequence

For every operation, the application boundary must:

1. Resolve a trusted actor mode and tenant scope appropriate to the operation.
2. Validate command shape and target identifier without disclosing protected resource state.
3. Resolve the canonical subject/resource relationship through approved contracts.
4. Evaluate the specific action against the resource, actor, tenant, purpose and applicable policy.
5. Evaluate consent and field-level disclosure rules where personal data is exposed.
6. Perform the authorized repository operation with tenant/resource scoping and expected revision.
7. Record the required audit outcome and durable side effects.
8. Return only the fields permitted for the declared purpose.

Default is deny. Missing, ambiguous, unavailable, timed-out or inconsistent authorization/identity/tenant evidence must not degrade into allow.

Visibility preference is a publication/discovery preference, not an authorization policy. Public presentation fields do not make global claims, private contact information, sensitive investor information, private assertions, or evidence public. Search/discovery requires its own opt-in/purpose-aware query boundary and must not become an alternate path around resource authorization.

Consent must be granular enough to distinguish at least purpose, audience/tenant, fields or data category, and validity/revocation. The exact consent owner and contract remain an integration gate; Preneur must not invent a competing consent registry.

## 6. Optimistic concurrency

Each aggregate has an independent revision. Every state-changing command must carry the revision observed by the caller (or an equivalent server-issued concurrency token that maps unambiguously to that revision).

- Compare expected revision with the persisted revision inside the same atomic write boundary.
- On mismatch, return a stable application-level concurrency conflict; do not overwrite, auto-rebase, or silently retry a business mutation.
- A client may reload and explicitly reapply intent against the new state.
- A no-op domain operation must not create a revision, timestamp change, audit mutation event, or outbox event unless a separately mandated security/audit record is required.
- Claims and presentation revisions are independent. A change to one must not advance the other.
- Revision overflow or invalid domain transition fails without partial persistence.

A repository implementation must use a compare-and-set/update predicate or equivalent transaction isolation so two concurrent writers cannot both commit against the same expected revision.

## 7. Idempotency and retry semantics

Commands that can be retried by clients, queues or service callers and may cause durable side effects must accept an idempotency key at the application boundary.

The durable key scope must include, at minimum:

- trusted tenant scope where the operation is tenant-scoped;
- trusted actor/service identity and actor kind;
- operation/use-case identity;
- caller-provided idempotency key.

The record must bind the key to a canonical request fingerprint and the final outcome. Reuse of the same key with a different fingerprint is rejected. A retry with the same key and fingerprint returns the recorded outcome and must not repeat domain mutations, Document operations, notifications, audit side effects that are defined as once-only, or emitted integration events.

Idempotency records must be retained for a policy-defined period long enough to cover the retry/replay window and any applicable legal/audit obligations. Expiry and cleanup are explicit policies, not arbitrary cache TTLs. Never rely on an in-memory map for production idempotency.

For asynchronous processing, persist the command receipt/state transition before acknowledging durable acceptance. Consumers must be idempotent and use stable event/message identity. Poison messages and exhausted retries move to an observable quarantine/dead-letter path with operator recovery; they must not be silently dropped.

## 8. Transactions, multi-aggregate work and outbox

The application layer owns transaction boundaries and coordinates repository ports. Domain methods alone do not provide persistence atomicity.

- A single-aggregate mutation and its revision check must commit atomically.
- Claims and presentation are separate aggregates. Do not couple their revisions or imply that changing one automatically changes the other.
- A workflow touching both aggregates must declare whether it requires one local database transaction or a durable multi-step state machine.
- Cross-capability operations (Document, Security, Tenancy, Identity) must not be described as one ACID transaction unless the participating contracts and infrastructure actually guarantee it.
- Use a transactional outbox for events that must correspond to committed local state. Publish asynchronously, preserve stable event identity, and make consumers idempotent.
- For remote side effects, use explicit pending/completed/failed states, retries, timeout policy and compensating action where meaningful. Do not hold a database transaction open across unbounded remote calls.
- A failed remote authorization check must prevent protected data disclosure or mutation; a failed downstream notification must not roll back an already committed domain mutation unless the use-case contract explicitly requires synchronous atomicity.

Audit records, idempotency records, aggregate writes and outbox records must have clearly defined atomicity. Security audit requirements must not be silently dropped merely because the domain operation was a no-op.

## 9. Repository and read-model boundaries

Repository ports belong to the future Preneur application boundary, not the domain module. They must expose domain aggregates/snapshots and explicit scoping/concurrency semantics, not ORM entities or another capability's persistence model.

- Claims repository operations are keyed by canonical subject uniqueness and Preneur claims ID; no tenant key is added to the global claims aggregate.
- Presentation repository operations are always tenant-scoped and enforce the approved presentation cardinality.
- Global subject uniqueness must be enforced durably, including archived claims.
- Cross-tenant presentation queries are prohibited unless a separately authorized administrative or discovery use case explicitly permits them.
- Search projections are derived, purpose-limited read models. They must support deletion/revocation/visibility changes and cannot be the authority for access decisions.
- Cache keys must include the relevant tenant/resource/purpose scope; cache invalidation must follow visibility, consent, authorization and lifecycle changes.
- Do not expose raw repository methods through transport adapters.

## 10. Error semantics

The application boundary should define stable semantic outcomes without leaking protected resource details:

- validation failure;
- unauthenticated or missing trusted actor context;
- forbidden/authorization unavailable (fail closed);
- tenant/resource not found or intentionally indistinguishable;
- optimistic concurrency conflict;
- idempotency key reused with a different request;
- domain lifecycle conflict;
- claims uniqueness/reconciliation conflict;
- dependency unavailable or contract version incompatible;
- retryable transient failure;
- durable workflow pending/quarantined.

Transport adapters may map these to protocol-specific status codes, but the semantic distinction and non-disclosure policy must remain consistent. Do not leak another tenant's resource existence through a detailed conflict.

## 11. Audit, retention and deletion

Audit attribution must use the trusted actor contract and include operation, resource references, tenant scope where applicable, decision/outcome, correlation/causation and timestamp. Avoid logging biographies, private contact data, evidence contents, sensitive investor information, assertion statements or other unnecessary personal data.

Archiving is not deletion. Retention, legal hold, subject erasure, tenant offboarding, evidence-link revocation and audit retention must be governed by explicit capability-owned policies. Subject-global claims deletion cannot be performed independently by one tenant presentation owner. Any erasure workflow must coordinate the authoritative subject, all presentations, evidence links, search projections, caches, exports and legally retained audit data.

Preneur must not invent deletion semantics that conflict with Identity, Document, Tenancy or legal retention ownership.

## 12. Required contract and integration tests

Before production application implementation, test at least:

- tenant A cannot read or mutate tenant B's presentation by guessing IDs;
- a tenant member without resource permission cannot access protected profile data;
- subject UUID, principal ID and Tenancy UserRef are not interchangeable;
- missing or unavailable authorization fails closed;
- a caller cannot self-assign reviewer/service/admin authority through command fields;
- claims and presentation revisions advance independently and stale writes conflict;
- two concurrent creates for one canonical subject converge to one claims aggregate;
- idempotent retries do not repeat side effects; mismatched fingerprints are rejected;
- outbox publication and consumers tolerate duplicate delivery;
- no-op operations do not create domain revision/outbox changes;
- field-level consent, revocation and visibility changes affect reads and search projections;
- evidence access requires Document authorization and remains tenant-scoped;
- background/service commands carry verifiable actor provenance;
- migration retries, quarantines, reconciliation and rollback preserve source lineage.

Use synthetic fixtures and contract tests against released capability contracts. Unit tests with mocked authorization alone are not evidence of cross-capability integration correctness.

## 13. Release and implementation gates

Do not create the application module or add cross-repository dependencies until all relevant gates are satisfied:

1. Identity, Security, Core/Tenancy and Document publish immutable public artifacts with documented compatibility policy.
2. A clean consumer build resolves the exact released coordinates and dependency closure without local snapshots.
3. Security publishes and tests explicit HUMAN/SERVICE/PLATFORM actor semantics; service workloads additionally require a concrete verifier, authoritative registration/policy evaluation, resource-owner checks, durable decision evidence and ingress-specific integration tests.
4. Identity/Security/Tenancy define the canonical subject, principal and membership mapping without UUID-equality shortcuts.
5. Document exposes a released application contract with fail-closed authorization, tenant scope, pinned-version semantics and actor attribution.
6. Product/security owners approve subject-global claims read/write authority, reviewer authority, tenant-local presentation cardinality, consent/purpose rules and discovery policy.
7. Owners approve subject merge/deletion, tenant offboarding, retention, legal hold, evidence revocation and audit obligations.
8. Persistence design proves claims uniqueness, tenant isolation, optimistic concurrency, durable idempotency, transaction/outbox behavior and migration reconciliation.
9. Contract tests cover interactive and non-interactive execution and the failure modes listed above.

Until these gates are met, the correct next work is upstream contract stabilization and domain-level correctness—not speculative application wiring.
