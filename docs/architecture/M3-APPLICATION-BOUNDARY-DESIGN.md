# M3.3 — Preneur application boundary design

## Status

**Target design only — not yet an implementation contract.** This document defines the intended hexagonal shape without selecting unresolved profile scope, external artifact versions or security semantics.

See [M3.3 Cross-repository readiness audit](M3-APPLICATION-BOUNDARY-READINESS.md) for verified source contracts and blockers.

## 1. Dependency direction

```
inbound adapter (HTTP, messaging, internal caller)
                    |
                    v
          application use case
             |          |
             v          v
       domain model   outbound port
                          |
                          v
             adapter implementing port
                          |
                          v
        released Identity / Security / Tenancy / Document contracts
```

Rules:

- `numou-preneur-domain` stays framework-free and persistence-free.
- A future `numou-preneur-application` module depends on the domain and approved public contracts only.
- Inbound adapters depend on application use cases; the application must not depend on REST, Quarkus, database or transport types.
- Persistence and external integrations implement outbound ports.
- Do not create a public Preneur SPI for its own internal repository; keep repository ports internal to the application module unless a real external adapter use case is demonstrated.
- Do not depend on private packages, other capabilities' persistence entities or shared database tables.

## 2. Candidate commands

The following are use-case names, not approved Java records or transport schemas:

| Command | Intent | Domain effect |
|---|---|---|
| CreateProfessionalProfile | Create a profile for a validated canonical subject | Create aggregate |
| UpdateProfessionalProfile | Change display name/headline/biography/visibility | Mutate active aggregate |
| AddProfessionalRole | Add descriptive role | Mutate active aggregate |
| ReplaceProfessionalSkills | Replace bounded skill collection | Mutate active aggregate |
| AddCareerExperience | Add career experience | Mutate active aggregate |
| AddProfessionalAssertion | Attach a provenance-aware claim | Mutate active aggregate |
| SubmitProfessionalAssertion | Submit a claim for external review | Transition assertion |
| ArchiveProfessionalProfile | Archive presentation | Lifecycle transition |
| RestoreProfessionalProfile | Restore archived presentation | Lifecycle transition |

Every mutating command will require an expected aggregate revision once a persistence boundary exists. Commands must use an explicit operation time supplied by the application boundary; domain code must not read the system clock. Repeated no-op mutations must not advance revision or emit events.

## 3. Candidate queries

| Query | Intent | Privacy requirement |
|---|---|---|
| GetOwnProfessionalProfile | Read the caller's own profile | Prove subject ownership through approved Security/Identity flow |
| GetProfessionalProfile | Read a profile by canonical subject | Apply authorization and field-level visibility |
| ListProfessionalAssertions | Read claims and their review state | Restrict evidence references and sensitive statements |
| GetPublicProfessionalProfile | Public presentation projection | Return only explicitly public, consented fields |
| FindProfessionalProfiles | Discover profiles | Do not implement until discovery scope, consent and indexing policy are approved |

A public profile query is not an unauthenticated repository lookup. It is a policy-filtered projection.

## 4. Application orchestration responsibilities

A future use case should orchestrate, in order:

1. Obtain trusted execution context from the approved Security contract; never accept caller-supplied principal or tenant IDs.
2. Resolve/validate the canonical subject through Identity's public contract where required.
3. Enforce the selected global/tenant profile scope and subject-ownership proof.
4. Invoke Security authorization for the specific profile resource/action; a verified principal or tenant membership alone is not sufficient.
5. Load the aggregate through an internal repository port using the approved scope key.
6. Enforce expected revision and domain lifecycle/invariants.
7. Persist aggregate and audit/outbox effects atomically under the approved transaction model.
8. Return a policy-filtered result; do not return persistence entities or evidence bytes.

This is an ordering model, not a claim that every supporting contract currently exists.

## 5. Candidate outbound ports

Port names below are conceptual and must not be committed as Java interfaces until the M3.3 gates close.

- `ProfessionalProfileRepository`: load/save/reconstitute by the selected profile scope key; compare expected revision atomically.
- `CanonicalSubjectLookup`: validate subject existence and kind without exposing Identity aggregates.
- `ProfileAuthorization`: authorize a principal/context for a profile resource/action; fail closed when unavailable.
- `ProfileAudit`: append privacy-safe audit facts with stable actor provenance.
- `ProfileUnitOfWork`: coordinate aggregate persistence and outbox/audit atomically if the selected adapter requires it.
- `EvidenceLinkQuery`: optional Document integration; tenant scope and authorization bridge must be verified before use.

Do not introduce separate ports for Tenancy membership until its owner has approved the membership subject/actor contract and product scope actually requires membership.

## 6. Revision, idempotency and failure semantics

- Require an expected revision on state-changing commands at the application boundary.
- Stale revisions return a conflict outcome; never silently overwrite newer profile state.
- A semantic no-op returns the existing revision and emits no event/audit mutation unless a separately approved access-audit policy requires a read record.
- Use idempotency keys only for externally retried operations with a documented uniqueness and retention policy; do not add decorative request IDs to domain aggregates.
- Missing trusted context, unavailable authorization, unknown subject, tenant mismatch, stale revision, repository failure or audit/outbox failure must fail closed.
- A successful mutation must not be reported before the persistence transaction commits.

## 7. Authorization and privacy test scenarios

Before implementation, contract tests should cover:

- No verified Security context.
- Verified principal but no canonical subject binding.
- Subject binding revoked, expired, wrong tenant or wrong subject kind.
- Caller attempts to substitute a principal, subject or tenant identifier.
- Profile belongs to a different tenant under tenant-scoped mode.
- Global-mode access without approved cross-tenant policy.
- Private profile read by an unrelated principal.
- Field-level visibility and consent changes.
- Assertion evidence reference hidden from public projection.
- Document link lookup when authorization bridge is absent or denies.
- Stale revision, duplicate command retry, transaction rollback and audit/outbox failure.
- Background/message execution without an explicitly verified service identity.

## 8. Deferred decisions

No Java application module, repository interface, endpoint, persistence mapping, migration or search index should be added until the profile scope and exact released capability contracts are approved. This prevents the application layer from hard-coding an incorrect ownership model or cloning security/tenant concepts.
