# M3.10 Tenancy Membership and Canonical Subject Mapping Audit

## Status

**Source audit complete; Preneur membership integration remains blocked pending an explicit cross-capability mapping contract and stable artifacts.**

This audit inspected the canonical Tenancy source in `andalus-ai/numu/core/tenancy` on its current `main` branch. It does not treat a repository port as proof of an application-level authorization contract, nor infer runtime guarantees from source shape alone.

## 1. Confirmed source contracts

### Membership aggregate

Source: [TenantMembership.java](https://github.com/andalus-ai/numu/blob/main/core/tenancy/tenancy-domain/src/main/java/tech/kayys/numou/tenancy/domain/membership/TenantMembership.java)

The aggregate stores:
- `TenantId tenantId`
- Foundation `UserRef user`
- `TenantMemberType type`
- `TenantMemberStatus status`
- audit metadata

Its documented purpose is the relationship between a user and one tenant. It explicitly distinguishes membership from authorization and employment. The lifecycle includes invitation, acceptance, suspension, reactivation and removal. The inspected aggregate does not carry Identity's canonical Person/Organization subject reference.

### Membership repository port

Source: [TenantMembershipRepository.java](https://github.com/andalus-ai/numu/blob/main/core/tenancy/tenancy-spi/src/main/java/tech/kayys/numou/tenancy/spi/port/TenantMembershipRepository.java)

The port exposes:
- `save(TenantMembership)`
- `findById(TenantId, TenantMembershipId)`
- `findByUser(TenantId, UserRef)`
- `exists(TenantId, UserRef)`

Membership lookup is explicitly tenant-scoped and keyed by `UserRef`. The port does not accept a canonical subject reference, Security principal, service actor, or platform actor. It is a repository port, not an authorization decision interface.

### Artifact lineage

The canonical module hierarchy is `numou-tenancy` → `numou-tenancy-domain` / `numou-tenancy-spi` / application and adapters. The inspected root and module POMs inherit `0.1.0-SNAPSHOT`; no immutable release was verified. A clean consumer build against a published artifact has not been performed.

## 2. What is not established

The inspected Tenancy source does not establish:
1. That Identity `CanonicalSubjectReference.subjectId` equals Foundation `UserRef`.
2. That a Person subject is necessarily a login user, or that an Organization subject is a user.
3. How one or more Security principals bind to a canonical subject and how that binding is resolved to a Tenancy `UserRef`.
4. How service or platform actors relate to membership. They must not be coerced into human membership.
5. Whether membership status alone grants any Preneur resource operation. It does not; Tenancy's own aggregate says authorization belongs elsewhere.
6. A stable public application service that Preneur can call to resolve membership and enforce its intended policy.

Absence of these facts in the inspected contracts is a contract gap, not proof that no mapping exists elsewhere in the wider platform. The owning teams must identify the authoritative source and contract before implementation.

## 3. Required ownership and integration decision

- **Identity** remains owner of canonical Person/Organization subject identity.
- **Security** remains owner of principal identity, trusted actor-kind/context and principal-to-subject binding verification.
- **Tenancy** remains owner of tenant membership and membership lifecycle.
- **Preneur** must not create a shadow `UserRef`, subject-to-user mapping table, membership aggregate, or authorization policy.

The cross-capability contract must explicitly define a trusted resolution path from an authenticated HUMAN principal to a canonical subject and, where the use case requires tenant membership, to the Tenancy membership identity. The mapping must be authoritative, tenant-aware, revocable, auditable and unambiguous. Do not implement it as UUID equality or as a caller-provided field.

For SERVICE actors, use Security's distinct service execution and service authorization path. Do not require a human `UserRef` membership or map service scopes to human roles. PLATFORM remains a separate explicitly trusted execution mode and must not be inferred from missing membership.

## 4. Preneur application rules

1. Resolve actor kind and trusted principal through Security before application authorization.
2. Resolve canonical subject through the approved Identity/Security binding contract; do not trust request DTO subject IDs as proof of ownership.
3. Obtain tenant scope from trusted execution context and validate the tenant-local presentation operation against the appropriate policy.
4. If the policy requires membership, call a Tenancy-owned public application boundary that evaluates membership for the resolved `UserRef` and tenant. Do not call the repository port directly from Preneur.
5. Treat ACTIVE membership as membership state only, not as permission to read or mutate a profile. Resource ownership, role, purpose, visibility, consent and field-level policy remain explicit authorization inputs.
6. For background workloads, preserve Security SERVICE/PLATFORM actor provenance; never fabricate a HUMAN membership context.
7. Fail closed on missing, ambiguous, stale, suspended or removed mapping/membership where the policy requires it.
8. Keep subject-global `ProfessionalClaims` access separate from tenant-local `ProfessionalPresentation` access. A tenant membership must not implicitly grant access to global claims or private evidence.
9. Keep Document evidence links tenant-scoped and authorized through Document's own application boundary.

## 5. Required upstream contract before implementation

Identity, Security and Tenancy owners should jointly publish or identify a versioned contract that answers:
- What is the canonical mapping key and authoritative owner?
- Is the mapping principal → subject → Tenancy user, or is there another approved path?
- How are organization subjects represented when a user acts for an organization, and where is representation authority verified?
- How are multiple principals, multiple subjects, account linking, unlinking, suspension, deletion and reassignment handled?
- How does the mapping behave across tenants and for invited-but-not-yet-accepted members?
- What trusted API returns the membership state, and what does it deliberately not authorize?
- What audit evidence and actor attribution are required?
- How are HUMAN, SERVICE and PLATFORM actor paths separated?
- What stable Maven coordinates and compatibility guarantees can consumers use?

The public API should expose only the minimum required immutable references and explicit outcomes. It should not expose internal aggregate or persistence types. Contract tests must cover tenant isolation, wrong-subject/wrong-user rejection, revocation, stale mappings, ambiguous mappings, organization representation, non-human actor separation and fail-closed behavior.

## 6. Readiness decision

**Preneur must not add Tenancy dependencies or implement membership resolution yet.** First obtain owner agreement on the authoritative mapping contract, publish stable immutable artifacts, and verify the full dependency closure from a clean consumer. Then implement a narrow Preneur application port against the released contract and test the policy boundary. Do not add a local mapping as a temporary workaround.

This is a source-level contract audit and design gate. It did not execute Tenancy tests, inspect deployed runtime configuration, or verify a published artifact. No runtime authorization or production-readiness claim is made.
