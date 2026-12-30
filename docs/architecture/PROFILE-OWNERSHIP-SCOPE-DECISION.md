# Profile ownership scope decision gate

## Status
**Open — owner decision required.** This document records the current evidence and constrains implementation until the owning capabilities approve a scope model. It does not silently choose global or tenant-scoped ownership.

## Context
Numou Preneur's professional profile is distinct from Numou Identity's canonical Person/Organization profile. Preneur references an Identity subject; it must not create or duplicate that subject.

The current Preneur aggregate contains professional presentation, roles, skills, career experiences and professional assertions. It has no tenant identifier, tenant context, actor context, persistence contract or application authorization boundary.

## Verified ownership constraints

### Identity
The current Numou Identity contributor guidance states:
- Identity owns canonical Person/Organization subjects and identity-owned profile data.
- PersonProfile and OrganizationProfile application operations require explicit tenant context and Security authorization.
- The distinction between global canonical-subject data and tenant-specific profile data must be explicitly decided before profile persistence.
- Identity subject references are not proof of authentication, membership, role or authorization.
- Identity's typed subject reference is distinct from Security principals, credential subject IDs, legacy User IDs and tenant membership actor IDs.

### Security
The current Numou Security contributor guidance states:
- Security owns principals, authentication, authorization enforcement and verified request/service execution identities.
- A principal is not an Identity subject.
- Principal-to-subject binding is a Security-owned, versioned lifecycle. A binding grants no tenant membership, organization representation, role, delegated authority or resource access.
- Callers must not supply principal or tenant IDs as proof; trusted execution context is required.

### Document
The current Numou Document contributor guidance states:
- Document owns document identity, metadata, classification, lifecycle, immutable versions and evidence links.
- Evidence links retain actor attribution and are tenant-owned.
- Document access must fail closed when no authorization bridge is installed.
- Preneur must keep evidence bytes and document lifecycle outside its own aggregates.

## Scope models requiring owner approval

| Model | Description | Consequences |
|---|---|---|
| Subject-global professional profile | One Preneur profile per canonical Identity subject, independent of tenant | Requires explicit global read/write policy, subject ownership proof, visibility/consent semantics, cross-tenant privacy model and conflict handling |
| Tenant-scoped professional presentation | A subject may have a separate Preneur presentation in each tenant | Requires trusted tenant context on every operation, tenant-scoped identity key and persistence constraints; profile content is not automatically portable across tenants |
| Hybrid | Subject-global professional claims plus tenant-local presentation/projection | Requires a precise split of fields, ownership, source permissions, synchronization and deletion/retention behavior; avoid duplicate truth |

No model is selected by this ADR. Similar-looking IDs or profile fields must not be used to infer scope.

## Required decisions before application or persistence work
1. Identity owner confirms the canonical subject reference contract and its intended use by Preneur.
2. Core/Tenancy owner confirms the trusted tenant context contract and whether Preneur resources must always be tenant-bound.
3. Security owner confirms the trusted actor/request context and the approved subject ownership/binding proof that Preneur may consume.
4. Product/domain owner selects subject-global, tenant-scoped or hybrid profile semantics, including which fields belong in each scope.
5. Document owner confirms the evidence-link contract and authorization path for tenant-owned evidence.
6. Owners define cross-tenant discovery rules, consent, field-level visibility, retention, deletion, audit and migration behavior.

## Interim implementation rules
- Keep the current Preneur domain framework-free and persistence-free.
- Do not add tenant IDs, principal IDs, actor strings, membership IDs or ad hoc context wrappers to domain aggregates.
- Do not add repository ports, application services, REST endpoints, search projections, persistence entities or migrations yet.
- Do not use display name, email, phone, UUID equality or OIDC subject strings to establish subject ownership.
- Do not treat a descriptive profile role or verified assertion as authorization, legal representation, employment, investment qualification or contractual commitment.
- Continue to model professional assertions as claims with provenance and lifecycle; external verification authority remains outside Preneur.
- Any future extension must be attached to the approved profile scope and must not create mutually exclusive entrepreneur/investor/advisor account types.

## Decision record
| Decision | State | Owner |
|---|---|---|
| Canonical subject reference contract | Exists in Identity-owned contract guidance; consumer compatibility must be verified against the released artifact | Identity |
| Trusted actor and subject-binding contract | Security-owned lifecycle is documented; consumer-facing released SPI compatibility must be verified | Security |
| Tenant context and resource scope | Not confirmed for Preneur | Core/Tenancy |
| Preneur profile scope | Open | Product/domain owner with Identity and Core/Tenancy |
| Evidence-link integration | Deferred | Document and Security |

## Exit criteria
M3 may proceed to application/API design only when the above decisions are recorded with exact released artifact coordinates and compatibility constraints. Until then, documentation and framework-free domain refinements are allowed; persistence and authorization behavior are not.


## M3.4 cross-capability evidence refresh

The following evidence was checked during the M3.4 decision preparation:

| Capability | Current evidence | Implication for Preneur |
|---|---|---|
| Identity | Identity contributor guidance says PersonProfile and OrganizationProfile application operations require explicit tenant context and Security authorization. Canonical subjects and typed subject references remain Identity-owned. The root reactor and contract guidance are still on `0.1.0-SNAPSHOT`; an independently released immutable consumer artifact was not verified in this audit. | Preneur may reference canonical subjects, but must not infer that canonical subject ownership makes every profile operation global or bypass Identity's tenant authorization model. |
| Security | Security's binding lifecycle explicitly scopes principal-to-subject bindings to a verified tenant. The binding is association metadata only and grants no membership or resource permission. Security's own design still calls for a split between proof consumption and Identity subject resolution. | A tenant-scoped binding is not a global profile key. Preneur must not use binding existence as proof of tenant membership, profile ownership or authorization. |
| Core/Tenancy | The separate `numou-tenancy` repository README identifies itself as transitional staging; it says the canonical source remains `andalus-ai/numu` under `tenancy/`. The canonical source contracts and a stable published SPI were not verified in this pass. | Do not base Preneur integration on the staging repository or its snapshot coordinates. Obtain the current source-monorepo contract and owner confirmation. |
| Document | Document architecture requires explicit tenant ownership for evidence links and tenant-scoped repository/authorization checks. | Evidence links remain tenant-scoped even if a future Preneur claim is subject-global. A global claim must not imply globally accessible evidence. |

These findings refine the integration gates but do not settle the product-level scope of Preneur data. In particular, Identity's tenant-authorized profile operations are not evidence that Preneur itself must be tenant-scoped, and Security's tenant-scoped subject binding is not evidence that a canonical Identity subject is tenant-owned.

## M3.4 product/domain decision — hybrid approved

**Decision: approved by the product/domain owner on 2026-12-30.** The hybrid model is the target architecture for subsequent domain evolution. Approval selects the ownership split; it does not approve application authorization, persistence, public discovery, or unverified cross-capability contracts.

Rationale:
- A canonical Person/Organization subject may participate in multiple Numou tenants and capabilities; duplicating professional history and skills independently in every tenant risks inconsistent claims.
- Tenant-local presentation allows each tenant or product context to control its own headline, biography, descriptive role emphasis, entrepreneur/investor/advisor sections and visibility choices.
- A subject-global claim does not mean public or cross-tenant disclosure. Global claims should default to private, and every read/discovery path must apply explicit consent, purpose, field-level visibility, tenant policy and source permissions.
- Evidence and proofing remain separately governed. Tenant-owned Document evidence links do not become globally readable because a claim is stored at subject scope.

### Candidate ownership split

| Data | Candidate scope | Notes |
|---|---|---|
| Canonical Person/Organization identity | Identity subject scope | Preneur stores only a typed opaque reference; no duplicate legal/canonical identity fields. |
| Professional skill and career claims | Subject-global claim scope | Claims remain provenance-aware and may be private; tenant-specific evidence references retain their own scope. |
| Professional assertions and lifecycle | Subject-global claim scope | Verification authority and evidence remain external; visibility is separately controlled. |
| Display name, headline and biography | Tenant-local presentation | Avoid a single tenant's branding or presentation preference becoming another tenant's truth. |
| Descriptive professional roles | Tenant-local presentation by default | Contextual emphasis is not a credential, appointment or authorization. Revisit only with a clear cross-tenant semantic contract. |
| Entrepreneur/investor/advisor sections | Tenant-local presentation | These are context-specific descriptive sections, not account types or legal/financial status. |
| Visibility and discovery preferences | Tenant-local policy/input | Never treat a single global visibility flag as sufficient authorization for all consumers. |
| Venture, opportunity, deal and partnership references | Opaque references to owning capabilities | Tenant and resource authorization remains with the owning capability. |
| Evidence/document links | Document-owned and tenant-scoped | Preneur may retain typed references only after Document/Security publish a stable, authorized integration contract. |

### Consequences if hybrid is approved

The current `ProfessionalProfile` aggregate combines subject reference, presentation fields, claims, assertions and tenant-agnostic visibility. It must not simply gain a nullable tenant ID. Before application/persistence work, the domain design should be revised into clearly separate subject-global claim and tenant-local presentation models, with explicit aggregate identity, revision, lifecycle and consistency rules.

A subject-global claim can be referenced by more than one tenant presentation, but no tenant presentation may mutate another tenant's presentation. A tenant must not be able to change a global claim without the approved subject-owner authorization policy. Cross-tenant discovery must be opt-in and field-scoped; default-deny is required when consent or authorization evidence is missing.

### Remaining integration approvals and gates

The ownership decision is selected. Before application/persistence integration, the Identity, Security, Core/Tenancy and Document owners must still explicitly approve:
1. Whether professional claims are subject-global, and which claim categories qualify.
2. Which presentation fields are tenant-local and whether any fields need tenant-global shared templates.
3. Who may create, amend, verify, withdraw and disclose subject-global claims.
4. How consent, revocation, subject merge/deletion, tenant offboarding, retention and legal holds interact.
5. Whether public profile discovery exists independently of tenant membership, and which explicit policy governs it.
6. The exact released public artifacts and contract versions for Identity subject references, Security trusted actor context, Tenancy context/membership and Document evidence links.

The next domain increment introduces separate claims and presentation aggregates without adding tenant/principal/actor fields or integrations. Application services, repository ports, persistence, REST, search projections and migrations remain gated on the exact trusted contracts and owner approvals listed above.


## M3.5 approved domain split

The first implementation increment adds two separate framework-free aggregates alongside the existing `ProfessionalProfile` compatibility aggregate:

- `ProfessionalClaims` (`ProfessionalClaimsId`) owns subject-global skills, career experiences and professional assertions. It deliberately excludes presentation fields, visibility and tenant identifiers.
- `ProfessionalPresentation` (`ProfessionalPresentationId`) owns tenant-local display name, headline, biography, descriptive roles, entrepreneur/investor/advisor sections and visibility preference. It deliberately excludes skills, career history and assertions.

Both aggregates retain independent revisions, timestamps and reversible archive lifecycles. Exact duplicate additions/updates are no-ops; conflicting normalized codes and invalid assertion transitions are rejected. Each aggregate references the same opaque canonical subject reference, but that reference is not an authorization credential.

The legacy `ProfessionalProfile` remains in place during an explicit compatibility/migration period. It is not the target aggregate model and must not receive new scope-specific fields. This increment does not yet provide a cross-aggregate transaction, migration mapper, tenant repository key, or application service. Tenant isolation must be derived from verified Core/Tenancy context at the future application/repository boundary; callers must not choose a tenant by supplying an arbitrary string to this domain model.

Claims being subject-global does not make them publicly readable or universally mutable. Subject-owner authorization, consent, purpose limitation, field-level disclosure, revocation, tenant offboarding, retention, deletion/merge, and Document evidence access remain separate policy/integration concerns.


## M3.6 legacy split migration contract

The domain now provides `LegacyProfessionalProfileSplit.from(legacy, claimsId, presentationId)` as a lossless in-memory mapping of one legacy aggregate snapshot into the two approved aggregates.

### Mapping rules

| Legacy fields | Destination |
|---|---|
| Canonical subject reference | Both aggregates, unchanged and opaque |
| Skills, career experiences, professional assertions | `ProfessionalClaims` |
| Display name, headline, biography, visibility preference | `ProfessionalPresentation` |
| Descriptive roles and entrepreneur/investor/advisor sections | `ProfessionalPresentation` |
| Revision, createdAt, updatedAt | Preserved independently on both aggregates |
| Archive status and archive timestamp | Preserved on both aggregates |

The split mapper requires both destination aggregate identifiers. It does not derive a tenant, infer tenant ownership from the legacy profile ID, or accept an untrusted tenant string. The migration adapter must resolve the owning tenant from trusted historical records and allocate the presentation ID in that verified scope before invoking the mapper. If ownership is ambiguous or absent, quarantine the source record for reconciliation; do not guess, duplicate it across tenants, or silently promote it to a global presentation.

### Repeatability, consistency and rollback

- Re-running the mapper with the same immutable source snapshot and the same destination IDs produces equivalent destination snapshots. Durable idempotency requires a migration ledger with a unique source-profile-to-destination mapping and source revision/hash.
- The ledger must enforce one claims destination per canonical subject according to an explicit deduplication policy. Multiple legacy profiles for the same subject are a merge/reconciliation case, not permission to create duplicate global claim sets or overwrite one another.
- Persist both destination aggregates and the migration ledger entry atomically in the future persistence adapter. If the transaction cannot be atomic, use a durable staged state machine with reconciliation; never mark a source migrated before both targets are durable.
- Verify field counts, assertion IDs/lifecycle, canonical subject reference, timestamps, archive state and tenant presentation owner before cutover. Conflicts must stop the batch and produce an auditable reconciliation record.
- Keep the legacy source read-only and available through a rollback window. Cutover should be reversible by routing reads back to the legacy representation until all migrated records are verified; do not destructively delete legacy data in the split migration.
- This domain mapper does not implement persistence, migration ledger, tenant lookup, authorization, merge policy, dual-write, batch orchestration, cutover or rollback automation.

The mapping preserves aggregate snapshot metadata, not an event-by-event history of prior revisions. If the legacy persistence layer contains historical events/audit records, migrate those through their owning audit/event capability; do not fabricate them from the current aggregate snapshot.
