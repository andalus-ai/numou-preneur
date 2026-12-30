# Subject-global professional claims: deduplication and migration contract

**Status:** Architecture contract for the hybrid profile migration. This document does not implement persistence, application services, or a migration runner.

## 1. Purpose

The hybrid model allows one canonical Person or Organization subject to have one subject-global ProfessionalClaims aggregate and multiple tenant-local ProfessionalPresentation aggregates.

A legacy ProfessionalProfile snapshot contains both kinds of data. Migration must not create a separate global claims aggregate for every tenant presentation, because that would fork the subject's professional history and assertions.

## 2. Identity and uniqueness invariant

The application/persistence boundary must enforce:

- At most one ProfessionalClaims aggregate is registered for a canonical subject reference in the applicable identity namespace, regardless of archive state.
- The canonical subject reference is the stable key supplied by Numou Identity. It must be treated as a typed opaque contract value; do not parse display strings, infer subject type, or substitute a principal, user, membership, or tenant identifier.
- The claims aggregate identifier is Preneur-owned and is not the canonical Identity subject identifier.
- Multiple ProfessionalPresentation aggregates may reference the same subject-global claims aggregate. Their tenant ownership and presentation data remain independent.
- A presentation must never be used as evidence that its tenant may read or mutate subject-global claims.

The uniqueness constraint is not an invariant that an individual in-memory aggregate can enforce. It requires a repository uniqueness constraint and application-level conflict handling. The domain module must not add a database dependency or a caller-supplied tenant key to ProfessionalClaims.

## 3. Legacy migration decision table

For each legacy profile, the migration coordinator first resolves the canonical subject reference and the trusted tenant owner from authoritative migration inputs. It then applies the following policy:

| Existing claims for subject | Incoming legacy global-claims snapshot | Required action |
| --- | --- | --- |
| None | Valid snapshot | Create one claims aggregate and record the durable source-to-target mapping. |
| One | Semantically identical snapshot | Reuse the existing claims aggregate ID; create or map the tenant-local presentation independently. |
| One | Different snapshot | Quarantine for explicit reconciliation; do not overwrite, union, or select a winner automatically. |
| More than one | Any snapshot | Treat as an integrity incident; stop writes for that subject and reconcile duplicates before continuing. |
| Subject reference unresolved or ambiguous | Any snapshot | Quarantine; do not create either aggregate. |
| Tenant owner unresolved or ambiguous | Any snapshot | Do not create a presentation; do not infer tenant ownership from profile contents. |

A retry with the same source profile and resolved destination mapping must be idempotent. Reusing an existing claims aggregate must not increment its revision or update its timestamp.

## 4. Snapshot equivalence and conflict policy

Equivalence must be conservative and deterministic. Compare the complete global-claims snapshot, including:

- the exact canonical subject reference;
- the complete skill set and proficiency values;
- career experience values, including organization/title, dates and current-role state;
- every professional assertion's identifier, kind, statement, provenance, source reference, lifecycle status and lifecycle timestamps/decision reference;
- aggregate revision, creation/update timestamps and archive state where those are part of the source snapshot contract.

Do not compare only counts, labels, or display names. Do not use a lossy normalization that discards provenance or lifecycle information. Collection ordering must be preserved unless a separately approved canonical ordering contract exists.

If two snapshots differ, the migration coordinator must retain source references and a reasoned conflict record for authorized human/domain-owner reconciliation. It must not merge lists, prefer the newest timestamp, treat a verified assertion as automatically overriding another, or infer that one tenant's snapshot is authoritative.

If source snapshots represent the same real-world assertion but have different assertion IDs, that is still a conflict under the conservative default. An explicit reconciliation may establish an approved identity mapping; the migration itself must not guess.

## 5. Presentation cardinality and isolation

The claims uniqueness rule does not imply that presentations can be collapsed.

- Each presentation mapping must retain the trusted tenant owner resolved by the migration boundary.
- Distinct tenant-local presentations remain distinct even when they reference the same claims aggregate.
- The migration must not assume a universal one-presentation-per-subject-per-tenant rule until the product/application owner approves that cardinality and its uniqueness key.
- If multiple legacy profiles resolve to the same tenant and subject, preserve their source IDs and quarantine the cardinality ambiguity rather than silently choosing or merging one.
- Tenant context must come from verified Core/Tenancy contracts, not a tenant field supplied by the legacy profile or request body.

## 6. Concurrency, atomicity and retries

The future application/persistence implementation must provide:

1. A unique repository constraint on the canonical subject key for claims.
2. A transactional create-or-load path. Concurrent first migrations for the same subject must converge on one claims aggregate; a uniqueness race must reload and compare the winning snapshot, not create a second row.
3. A durable idempotency ledger keyed by the stable legacy source identity and migration version, recording resolved subject, presentation ownership, target aggregate IDs and outcome.
4. Atomic claims/presentation/mapping writes where supported. If cross-store atomicity is unavailable, use an explicit resumable state machine with durable intermediate states and reconciliation; never mark a migration complete before all required writes are durable.
5. Optimistic revision checks for later claims mutations. A stale write must fail with a conflict and must not silently replace a newer snapshot.
6. Fail-closed handling for missing identity, tenant, actor, authorization or document-evidence contracts.

The in-memory LegacyProfessionalProfileSplit mapper is a pure snapshot transformation only. It does not implement deduplication, tenant resolution, authorization, transactionality, retries, or durable idempotency.

## 7. Reconciliation and operational safeguards

Quarantined records must be inspectable by an authorized operator with source lineage, conflict category and enough data to resolve the issue without exposing private evidence unnecessarily. Reconciliation decisions must be auditable and attributable through the trusted actor contract.

Do not delete or mutate legacy source records during the initial migration window. Keep a read-only rollback/reconciliation window and verify:

- every migrated source has a durable mapping or explicit quarantine outcome;
- no canonical subject has more than one claims aggregate;
- each presentation is linked to its resolved subject and trusted tenant owner;
- source and target snapshots match under the approved equivalence rules;
- archive state and assertion lifecycle/provenance are preserved;
- no tenant can read or mutate another tenant's presentation or access global claims without the subject-owner policy.

Legacy source retirement is a separate, explicitly approved operation after reconciliation and retention checks.

## 8. Release gates

Before implementing the application or persistence boundary, verify immutable, compatible public artifacts and contracts for Identity, Security, Core/Tenancy and Document. Also approve subject-global claims mutation/disclosure authority, consent and revocation, subject merge/deletion, tenant offboarding, retention/legal hold, and presentation cardinality.

Until those gates are met, this contract is documentation only. Do not add a repository, database schema, migration runner, REST endpoint, search projection, cross-capability dependency or authorization bypass.
