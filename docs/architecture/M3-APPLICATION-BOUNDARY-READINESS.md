# M3.3 — Application boundary readiness audit

## Status

**Blocked — contract and product decisions are not yet sufficient for a safe application boundary.**

This audit records what was verified in the current `andalus-ai/numu` source tree on 2026-12-29. It is not a claim that the wider Numou ecosystem has no Identity or Security repositories; the audit is limited to the accessible Numou repository tree and published documentation inspected for this milestone.

## Findings

### 1. Profile ownership scope remains undecided

Preneur's M3.1 decision record still leaves three materially different models open:

- Subject-global professional profile.
- Tenant-scoped professional presentation.
- Hybrid global claims plus tenant-local presentation.

No product/domain owner selection or field-by-field scope decision is recorded. This blocks repository key design, uniqueness constraints, command authorization policy, discovery projections and deletion/retention behavior.

### 2. Identity subject contract: guidance exists; released consumer contract is unverified

Numou architecture guidance identifies Ecosystem Party as the intended canonical cross-domain identity owner and explicitly prohibits implicit UUID equivalence between `PersonRef` and `PartyId`. The identity mapping decision also records that the inspected Party foundation does not yet prove a complete Party aggregate/repository/persistence contract.

The accessible `numu` source tree contains `IdentitySubjectRef` vocabulary under Ecosystem, but this audit did not verify a released, consumer-ready artifact coordinate and compatibility guarantee for Preneur. Do not replace Preneur's opaque subject reference or add an implicit conversion.

**Required evidence:** Identity/Ecosystem owner confirmation of the canonical subject reference type, artifact coordinate/version, supported lookup/validation contract, global-vs-tenant semantics, and compatibility policy.

### 3. Core/Tenancy: source exists, but the inspected module is snapshot-versioned

The current tree contains `core/tenancy/tenancy-domain` and `core/tenancy/tenancy-spi`. The SPI POM inherits version `0.1.0-SNAPSHOT` from `numou-tenancy` and depends on the domain module at the same project version.

That is evidence of source-level module structure, not evidence of a released stable contract suitable for an independently built Preneur consumer. The inspected POM describes repository/provisioner ports; it does not by itself establish the trusted request execution context, tenant resource-scope policy, or approved way for Preneur to obtain that context.

**Required evidence:** Core/Tenancy owner supplies released coordinates and documents the trusted tenant-context propagation/validation contract, resource scope, membership revalidation expectations, and in-process/distributed compatibility.

### 4. Security: documented ownership, consumer-facing SPI not verified

Numou security guidance assigns principals, authentication, authorization enforcement and verified request/service execution identities to Security. It also separates principals from Identity subjects and states that principal-to-subject binding grants no tenant membership or resource access by itself.

The accessible repository tree and inspected security baseline do not establish an exact released Security SPI coordinate and supported Preneur-facing actor/subject-binding contract. The security baseline itself flags tenant-bound human authentication alignment as an unresolved release gate.

**Required evidence:** Security owner supplies the released contract and exact artifact coordinate for trusted actor context, subject-binding proof, authorization decision requests, tenant binding, failure semantics and supported deployment modes. Preneur must not accept caller-provided principal, actor or tenant identifiers as authority.

### 5. Document evidence integration: semantic guidance exists, artifact/authorization bridge unverified

The Document evidence-link architecture specifies tenant-scoped, append-only links, optional immutable version pinning, actor attribution and a separate authorization obligation for both the document and target aggregate. It explicitly states that opaque aggregate type/ID references are not permission checks.

This audit did not verify a released Document application contract or a supported authorization bridge that Preneur can consume. No evidence bytes or Document lifecycle should be copied into Preneur.

**Required evidence:** Document and Security owners confirm released link/query contracts, tenant scoping, version semantics, actor attribution, authorization bridge installation/fail-closed behavior, and deletion/retention implications.

## M3.3 decision register

| Decision/evidence | Current state | Blocks |
|---|---|---|
| Product selection of global, tenant-scoped or hybrid profile | Open | Aggregate identity, uniqueness, privacy and discovery |
| Canonical Identity subject contract and released coordinates | Source vocabulary/guidance found; released consumer contract unverified | Subject resolution and ownership proof |
| Trusted Tenancy context/resource-scope contract | SPI source found at 0.1.0-SNAPSHOT; released contract unverified | Tenant-aware commands and repository scope |
| Trusted Security actor and subject-binding contract | Ownership guidance found; released consumer SPI unverified | Authorization and audit attribution |
| Document evidence-link and authorization bridge | Architecture guidance found; released contract/bridge unverified | Evidence commands and projections |
| Consent, cross-tenant discovery, retention, deletion, audit and migration policy | Not approved | Public projections and persistence |

## Safe work that can proceed now

- Keep M3.2's framework-free profile domain and composable sections.
- Specify command/query use cases as behavior-neutral design notes only, clearly marking unresolved context inputs.
- Define application-level invariants that do not depend on external identity or tenant semantics: expected-revision checks, aggregate lifecycle checks, idempotent no-op behavior and validation.
- Prepare contract-test scenarios without binding them to invented types or dependencies.

## Work that must not proceed yet

- No guessed Maven coordinates, SNAPSHOT dependency adoption, or locally copied Identity/Security/Tenancy types.
- No Preneur-owned `TenantId`, `PrincipalId`, `ActorId`, membership, trusted context or subject-binding model.
- No caller-supplied identifier treated as proof of authority.
- No repository ports whose key/scope would prematurely select global or tenant ownership.
- No REST endpoints, persistence entities, migrations, search projections or evidence-link writes.
- No claim that a verified assertion or profile role grants authorization, legal capacity, employment, appointment or investment qualification.

## Exit criteria for implementation

M3.3 application implementation may start only after all of the following are recorded:

1. Product/domain owner selects the profile scope and approves field-level scope, visibility and portability.
2. Identity/Ecosystem owner confirms the canonical subject contract, released coordinates and supported lookup/ownership-proof semantics.
3. Core/Tenancy owner confirms released trusted tenant context and resource-scope contracts.
4. Security owner confirms released trusted actor, subject-binding and authorization contracts.
5. Document and Security owners confirm the evidence-link and authorization integration contract.
6. Owners approve consent, cross-tenant discovery, retention, deletion, audit and migration semantics.
7. Preneur records dependency compatibility and adds contract tests against the exact released artifacts.

Until then, M3.3 remains an evidence and design gate, not an application-runtime implementation.
