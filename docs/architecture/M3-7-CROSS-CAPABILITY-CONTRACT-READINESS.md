# M3.7 Cross-Capability Contract Readiness Audit

## Status

**Audit complete; application/persistence integration remains gated.**

This document records a source-level audit of the current default branches of:

- [Numou Identity](https://github.com/andalus-ai/numou-identity)
- [Numou Security](https://github.com/andalus-ai/numou-security)
- [Numou Core](https://github.com/andalus-ai/numu), specifically `core/tenancy/`
- [Numou Document](https://github.com/andalus-ai/numou-document)

The audit does not treat contributor guidance as proof of an implemented contract. Findings below distinguish source contracts from architectural policy. Maven coordinates were inspected in the current POMs. Each inspected root/module lineage is currently `0.1.0-SNAPSHOT`; no GitHub Releases were returned for these repositories during this audit. This is not a claim that package registries contain no artifacts; package publication and immutable artifact resolution still require a clean-room consumer check.

## 1. Identity — canonical subject reference

**Inspected contract**

- Artifact: `tech.kayys.numou:numou-identity-contract:0.1.0-SNAPSHOT`
- Source: [CanonicalSubjectReference.java](https://github.com/andalus-ai/numou-identity/blob/main/numou-identity-contract/src/main/java/tech/kayys/numou/identity/contract/subject/CanonicalSubjectReference.java)
- POM: [numou-identity-contract/pom.xml](https://github.com/andalus-ai/numou-identity/blob/main/numou-identity-contract/pom.xml)

The record carries a UUID `subjectId` and a constrained lower-case `subjectType` (`person` or `organization`). Its Javadoc explicitly says it does not establish authentication, principal ownership, tenant membership, representation authority, roles, or permission.

**Preneur decision**

- Keep the Preneur domain's canonical subject reference opaque and semantically aligned with Identity's Person/Organization reference.
- Do not equate subject UUID with Security Principal ID, legacy Identity User ID, Tenancy `UserRef`, or any actor identifier.
- Do not add an Identity dependency until a stable released artifact and consumer compatibility check are available.
- Do not make profile access depend on Identity profile APIs; Preneur's professional claims and presentation are separate capability-owned data.

## 2. Security — trusted actor and authorization

**Inspected contracts**

- Artifact: `tech.kayys.numou:numou-security-spi:0.1.0-SNAPSHOT`
- [VerifiedPrincipalContext.java](https://github.com/andalus-ai/numou-security/blob/main/security-spi/src/main/java/tech/kayys/numou/security/spi/context/VerifiedPrincipalContext.java)
- [CurrentPrincipalContextPort.java](https://github.com/andalus-ai/numou-security/blob/main/security-spi/src/main/java/tech/kayys/numou/security/spi/port/CurrentPrincipalContextPort.java)
- [CanonicalSubjectBindingVerifierPort.java](https://github.com/andalus-ai/numou-security/blob/main/security-spi/src/main/java/tech/kayys/numou/security/spi/port/CanonicalSubjectBindingVerifierPort.java)
- [TenantMembershipResolver.java](https://github.com/andalus-ai/numou-security/blob/main/security-spi/src/main/java/tech/kayys/numou/security/spi/port/TenantMembershipResolver.java)

`VerifiedPrincipalContext` contains a Security `Principal` and Foundation `TenantId`. `CurrentPrincipalContextPort` is explicitly for the current authenticated request context and may return empty for background jobs or unauthenticated requests. `require()` fails closed when no verified context exists.

The subject-binding verifier confirms a tenant/principal/subject association; its contract says this is not authorization. Security's contributor guidance defines separate trusted service-execution identity and service-authorization paths for non-HTTP workloads. A request context must not be copied into detached work or treated as a general background actor contract.

**Preneur decision**

- Interactive use cases must obtain the trusted principal and tenant from the approved Security boundary, never from request DTO fields.
- Application authorization must be explicit and delegated to Security's supported authorization contract; tenant membership alone is not resource authorization.
- Subject binding may be an input to an explicit subject-owner policy, but binding existence is not membership, legal representation, profile ownership, or permission.
- Security now documents explicit `HUMAN`, `SERVICE` and `PLATFORM` principal kinds, with separate request-human and non-HTTP service execution paths. Preneur must preserve those distinctions; do not infer platform authority from empty memberships, fabricate a universal `ActorContext`, or reuse request-scoped `VerifiedPrincipalContext` for detached work. Service workload use remains gated on a concrete trusted verifier, authoritative registration/policy evaluation, resource-owner checks, durable decision evidence and ingress-specific integration tests.
- No Security adapter implementation dependency is permitted from Preneur.

## 3. Core/Tenancy — tenant ownership and membership

**Canonical source**

The canonical Tenancy source is [andalus-ai/numu/core/tenancy](https://github.com/andalus-ai/numu/tree/main/core/tenancy), not the separate transitional staging repository.

**Inspected contracts**

- Artifact: `tech.kayys.numou:numou-tenancy-spi:0.1.0-SNAPSHOT`
- [TenantMembershipRepository.java](https://github.com/andalus-ai/numu/blob/main/core/tenancy/tenancy-spi/src/main/java/tech/kayys/numou/tenancy/spi/port/TenantMembershipRepository.java)
- [TenantMembership.java](https://github.com/andalus-ai/numu/blob/main/core/tenancy/tenancy-domain/src/main/java/tech/kayys/numou/tenancy/domain/membership/TenantMembership.java)
- [AcceptTenantMembershipUseCase.java](https://github.com/andalus-ai/numu/blob/main/core/tenancy/tenancy-application/src/main/java/tech/kayys/numou/tenancy/application/command/membership/AcceptTenantMembershipUseCase.java)

The repository port is tenant-scoped and keys membership lookup by `TenantId` plus Foundation `UserRef`. The membership aggregate describes a user's relationship with one tenant and explicitly distinguishes membership from authorization and employment. The inspected contract does not establish that a canonical Identity Person/Organization subject reference is the same thing as a Tenancy `UserRef`.

The inspected Tenancy SPI is a repository port, not by itself a trusted request-context or Preneur-facing membership authorization contract. No stable released consumer artifact was verified.

**Preneur decision**

- Tenant-local `ProfessionalPresentation` persistence must be keyed by a tenant scope obtained from trusted execution context.
- Do not derive tenant ownership from a profile ID, canonical subject ID, display field, or caller-supplied tenant string.
- Do not cast or map Identity subject UUIDs into `UserRef` by coincidence. Any subject-to-user/membership relationship must be established through an explicit Identity/Security/Tenancy contract.
- Use Tenancy-owned membership services/ports only through an approved stable public contract; do not depend on Tenancy domain entities or persistence internals.
- Migration must resolve the historical tenant owner from authoritative records and quarantine ambiguous records.

## 4. Document — evidence links and authorization

**Inspected contracts**

- Artifact lineage: `tech.kayys.numou:numou-document-modules:0.1.0-SNAPSHOT`
- [DocumentLinkRepository.java](https://github.com/andalus-ai/numou-document/blob/main/document/numou-document-application/src/main/java/tech/kayys/numou/document/application/port/DocumentLinkRepository.java)
- [DocumentLink.java](https://github.com/andalus-ai/numou-document/blob/main/document/numou-document/src/main/java/tech/kayys/numou/accounting/domain/document/DocumentLink.java)
- [Document AGENTS.md](https://github.com/andalus-ai/numou-document/blob/main/AGENTS.md)

The repository port takes an explicit tenant key for save and aggregate lookup. The link model supports a pinned immutable document version, optional aggregate revision, relationship and optional UUID actor attribution. The Document guidance requires tenant ownership on persistence keys and authorization checks, immutable/versioned evidence links, and a fail-closed default when its optional Identity authorization bridge is absent. The core Document adapter must not depend on the Identity adapter.

**Preneur decision**

- Preneur stores no document bytes and does not own document identity, version lifecycle, scanning, or evidence authorization.
- Evidence links remain tenant-scoped even when the linked professional claim is subject-global.
- A Preneur evidence integration must call a Document-owned application boundary through a stable contract; it must not access Document repositories or persistence directly.
- The current `String tenantId` and optional `UUID linkedBy` shapes are not sufficient reason to invent local tenant/actor wrappers. Their mapping must be defined by the released integration contract.
- If the Document authorization bridge or trusted actor attribution is unavailable, evidence access must fail closed.

## 5. Dependency and release gate

| Capability | Inspected artifact | Current source version | Consumer decision |
|---|---|---:|---|
| Identity | `numou-identity-contract` | `0.1.0-SNAPSHOT` | Semantics accepted; wait for stable release |
| Security | `numou-security-spi`, Security domain and service-registration PostgreSQL adapter | `0.1.0-SNAPSHOT` | Explicit actor kinds and separate service path documented; production verifier/policy/audit/ingress gates and stable release remain required |
| Core/Tenancy | `numou-tenancy-spi` | `0.1.0-SNAPSHOT` | Canonical source inspected; consumer context/membership contract and release required |
| Document | `numou-document` / `numou-document-application` | `0.1.0-SNAPSHOT` | Evidence semantics inspected; released application/authorization integration required |

Before adding Maven dependencies, complete all of the following:

1. Publish immutable, versioned public artifacts from the canonical repositories.
2. Verify artifact coordinates, checksums, POM dependency closure and API compatibility from a clean consumer build.
3. Confirm the intended principal/subject/membership mapping with Identity, Security and Tenancy owners.
4. Confirm interactive and non-interactive actor semantics against Security's explicit HUMAN/SERVICE/PLATFORM model; verify the concrete service verifier, registration/policy evaluator, resource-owner checks, structured audit and each ingress integration.
5. Confirm the Document authorization bridge, tenant ownership, actor attribution and version-pinned evidence behavior.
6. Add contract tests proving fail-closed behavior, tenant isolation, subject/principal non-equivalence, and no evidence access without authorization.

Do not add `0.1.0-SNAPSHOT` cross-repository dependencies as a shortcut. Do not create local copies of these contracts to bypass release readiness.

## 6. Preneur application boundary — design allowed, implementation gated

The eventual hexagonal boundary should be organized as follows:

- **Inbound adapters:** translate validated transport or message inputs into application commands. They never accept caller-supplied principal, tenant, actor or authorization facts as trusted authority.
- **Application use cases:** orchestrate profile operations, expected-revision checks, authorization calls, tenant scoping, transaction boundaries and idempotency.
- **Domain:** retain `ProfessionalClaims` and `ProfessionalPresentation` as framework-free aggregates. Domain methods receive domain values and explicit time; they do not call Identity, Security, Tenancy or Document.
- **Outbound ports:** keep repository ports and capability-facing ports in the application boundary. Implement adapters against released public contracts only.
- **Adapters:** implement persistence, Security/Identity/Tenancy/Document integration and transport concerns. Keep provider/framework dependencies out of the domain.

Candidate use-case families (not yet Java APIs):

- Claims: create, revise, archive/restore, append assertion lifecycle transitions and read authorized claim snapshots.
- Presentation: create for a trusted tenant, revise, archive/restore and read under tenant/resource policy.
- Migration: resolve trusted legacy owner, allocate stable destination IDs, map snapshot, persist both aggregates and ledger atomically (or use a durable staged state machine), verify, then cut over.
- Evidence: request an authorized Document link operation using tenant scope and verified actor attribution; never infer access from claim visibility.

No application module, repository interface, persistence schema, REST endpoint, migration runner, event contract or authorization adapter is introduced by this audit. Those remain separate implementation increments after the release and owner-approval gates.

## 7. Next implementation gate

The next useful work is contract publication/consumer verification in the owning repositories, not speculative Preneur wiring. Once stable contracts are available, implement the Preneur application module with narrow ports and contract tests, beginning with tenant-scoped presentation use cases and keeping global claims subject-owner authorization separate.

Until then, continue only framework-free domain work and architecture documentation. Hybrid-domain implementation PR #18 has since been merged. The approved split aggregates are now the baseline for future application design.


## 8. Security actor-model follow-up — 2027-01-01

A follow-up source/documentation review of the current `andalus-ai/numou-security` default branch refined the earlier Security findings.

### Confirmed current design

- Security's contributor guidance and `PRINCIPAL-KIND-AND-TENANT-BOUNDARY.md` define explicit `HUMAN`, `SERVICE` and `PLATFORM` principal kinds.
- The legacy three-argument Security Principal constructor is documented as HUMAN, including when its tenant-membership set is empty. Empty membership is no longer the intended platform signal.
- The interactive request filter is documented to accept HUMAN/USER tokens only; it does not promote a caller-controlled principal-kind claim into SERVICE or PLATFORM.
- SERVICE execution is separate from interactive request context. The service identity path verifies an opaque credential against trusted server-selected tenant and audience and checks validity; service authorization is a separate policy decision.
- Security has a service-principal registration domain/SPI and a `security-service-registration-postgres` adapter in its current Maven reactor. The adapter POM is still versioned `0.1.0-SNAPSHOT`.
- Security's service authorization guidance explicitly prohibits converting workload scopes to human roles or sending SERVICE actors through human `AccessRequest` / `PolicyPort` authorization.

### Remaining production gates

The presence of service registration domain and persistence is not proof of production workload authorization. Security's own readiness guidance still calls for a concrete trusted workload verifier, authoritative service registration and policy evaluation, exact action/resource grants, resource-owner authorization, structured durable decision evidence and ingress-specific tests. A source/documentation review cannot establish that deployed verifier configuration or all runtime paths are active.

### Preneur integration decision

1. Use the verified HUMAN request context only for interactive human use cases.
2. Use the Security service execution and service authorization contracts only for non-HTTP workloads after the owning team confirms their public API and production readiness.
3. Treat PLATFORM as a separate explicitly trusted mode; it is not an escape hatch for missing membership or failed tenant resolution.
4. Do not build a local actor-kind enum, local service-principal registry, workload token verifier, or scope-to-role mapper in Preneur.
5. Keep service actor provenance in application/audit orchestration; never copy it into `ProfessionalClaims` or `ProfessionalPresentation`.
6. Continue to block production application wiring until immutable artifacts, clean-consumer verification and the Identity/Security/Tenancy/Document integration gates are satisfied.

This follow-up inspected Security guidance, service authorization/registration architecture documents and the service-registration PostgreSQL module POM. It did not execute Security tests, inspect a deployed verifier, or verify a clean-consumer artifact. No claim of production readiness is made.
