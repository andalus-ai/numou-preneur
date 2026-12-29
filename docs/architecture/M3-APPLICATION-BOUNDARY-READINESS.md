# M3.3 — Cross-repository application boundary readiness audit

## Status

**Partially verified — runtime application implementation remains blocked.**

This revision corrects the earlier source audit by inspecting the actual capability repositories, not only the Numou catalog repository. Source refs inspected on 2026-12-29:

- `andalus-ai/numou-preneur:main`
- `andalus-ai/numou-identity:main`
- `andalus-ai/numou-security:main`
- `andalus-ai/numou-tenancy:main`
- `andalus-ai/numou-document:main`

This is a source/POM/documentation audit. It does not establish that artifacts were published to GitHub Packages, that deployed applications use these exact revisions, or that owner decisions have been approved.

## Verified contracts and limitations

### 1. Identity canonical subject reference exists in source

Repository: `numou-identity`

- Artifact: `tech.kayys.numou:numou-identity-contract`
- Source type: `tech.kayys.numou.identity.contract.subject.CanonicalSubjectReference`
- Shape: `UUID subjectId` plus stable lower-case `subjectType` (`person` or `organization`).
- Contract is framework-free and has no Identity aggregate, persistence, Security, Tenancy or Foundation runtime dependency.
- It explicitly does not prove authentication, principal ownership, tenant membership, representative authority or authorization.

**Release limitation:** the Identity root and contract module POMs currently declare `0.1.0-SNAPSHOT`. The contract source exists, but this audit did not verify a released immutable artifact/version. Preneur should preserve its opaque subject reference until an approved release is available and compatibility is tested.

### 2. Security exposes a verified request principal/tenant context

Repository: `numou-security`

- Artifact: `tech.kayys.numou:numou-security-spi`
- Source types: `VerifiedPrincipalContext` and `CurrentPrincipalContextPort`.
- Context contains a Security `Principal` and a verified `TenantId`; the port reads the active trusted request context and fails closed when absent.
- `CanonicalSubjectBindingVerifierPort` exists as a Security SPI boundary for verifying a subject/tenant association.
- Security domain contains a `PrincipalSubjectBinding` model and Security documentation assigns principal/binding lifecycle to Security.

**Limitations:**
- Security root and SPI POMs currently declare `0.1.0-SNAPSHOT`; no released immutable dependency was verified.
- `VerifiedPrincipalContext` is request-oriented and does not itself provide a canonical Identity subject.
- The current principal model does not expose an approved explicit actor-kind contract for all human/service/background execution modes.
- The verifier SPI currently accepts primitive subject UUID/type and one-time proof inputs; its source contract does not by itself make the caller's principal/tenant trustworthy. Callers must derive those from the verified context and use the Security-owned workflow.
- Background jobs and messaging executions must not reuse a missing HTTP context or manufacture an actor.

### 3. Tenancy owns membership, but its current membership subject/actor contract is not aligned

Repository: `numou-tenancy`

- Root artifact: `tech.kayys.numou:numou-tenancy`
- Membership SPI: `tech.kayys.numou:numou-tenancy-spi`
- Current `TenantMembership` stores Foundation `UserRef`, not Identity `CanonicalSubjectReference`.
- `InviteTenantMemberCommand` accepts a raw `String actor`.
- Membership lifecycle events identify the member but the inspected domain events do not consistently identify the acting actor.
- The root POM currently declares `0.1.0-SNAPSHOT`.

**Limitation:** The Tenancy owner decision recorded in M17 remains necessary: the semantic meaning/lifecycle of `UserRef`, whether membership is person- or account/principal-based, service-member semantics, and the trusted actor contract must be resolved before Preneur relies on tenant membership as an application boundary. Do not cast `UserRef` to a canonical subject or principal by UUID equality.

### 4. Document has a tenant-scoped evidence-link contract in source

Repository: `numou-document`

- Application port: `tech.kayys.numou.document.application.port.DocumentLinkRepository`.
- The port is tenant-scoped and append-only; it saves and queries links by tenant and aggregate reference.
- `DocumentLink` supports an immutable document version, aggregate revision and optional actor attribution.
- Document guidance requires tenant-scoped keys and authorization of both document and target aggregate; absent access-control bridge must deny.

**Limitations:**
- The Document reactor currently inherits `0.1.0-SNAPSHOT` from `numou-framework`; a stable released artifact coordinate was not verified.
- The application port currently takes tenant as a raw `String`, and the domain link stores `linkedBy` as UUID. Those are existing contracts, not permission to invent Preneur conversions.
- The optional Identity/access-control bridge and its runtime wiring must be verified before any evidence read/write use case is enabled.
- Evidence bytes and document lifecycle remain outside Preneur.

## Product and capability decisions still open

1. **Preneur profile scope:** subject-global, tenant-scoped or hybrid is still not selected. This remains the primary blocker for aggregate identity, repository key, uniqueness, privacy, discovery and retention.
2. **Identity contract release:** canonical reference source exists, but a stable released artifact/version and consumer compatibility are unverified.
3. **Security actor model:** verified HTTP principal/tenant context exists, but actor kind and service/background execution contracts remain incomplete for non-request workflows.
4. **Tenancy membership semantics:** current `UserRef` and raw actor fields need owner approval/migration design before they can support Preneur membership checks.
5. **Document authorization bridge:** link semantics exist; actual deployed bridge and authorization path must be verified.
6. **Privacy policy:** consent, field-level visibility, cross-tenant discovery, retention, deletion, audit and migration semantics require product/owner approval.

## Safe application architecture target

When the gates close, Preneur should use a conventional hexagonal dependency direction:

```
inbound adapters (later: REST / messaging / UI)
                |
                v
       application use cases
         |             |
         v             v
   domain aggregate   outbound ports
                          |
                          v
             adapters / public capability contracts
```

- Application owns commands, queries, use-case orchestration, authorization invocation, expected-revision handling and transaction boundaries.
- Domain remains framework-free and owns profile invariants only.
- Repository ports are outbound application ports, not public domain contracts.
- Inbound adapters translate validated transport DTOs into commands; they never accept caller-supplied actor/tenant identifiers as authority.
- Cross-capability contracts are consumed through released public artifacts or explicit adapters, never private classes or shared tables.
- Profile scope determines repository identity and must be decided first; do not design a misleading generic repository before that decision.

## M3.3 exit criteria

Runtime application implementation may start only after:

1. Product/domain owner selects global, tenant-scoped or hybrid profile semantics and approves field-level ownership/visibility/portability.
2. Identity owner confirms the canonical subject contract release and compatibility.
3. Security owner approves the principal/actor context and subject-binding workflow for the intended execution modes.
4. Core/Tenancy owner resolves `UserRef` semantics, membership subject type, actor attribution and tenant validation.
5. Document and Security owners verify the evidence-link authorization bridge and released integration contract.
6. Owners approve consent, cross-tenant discovery, retention, deletion, audit and migration policy.
7. Preneur records exact released dependency versions and adds contract tests against them.

Until these decisions are complete, proceed only with domain-only invariants and behavior-neutral application design. Do not add guessed dependency versions, tenant/actor clones, persistence, REST, search or evidence writes.
