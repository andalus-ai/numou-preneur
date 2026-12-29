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
