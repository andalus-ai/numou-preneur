# M3 — Profile composition and ownership scope

## Goal
Prepare composable entrepreneur, investor and advisor profile extensions without creating separate account types or crossing Identity, Security, Core/Tenancy, Document or business-capability ownership.

## Current result
M3.1 records the ownership/scope gate. M3.2 now adds framework-free, optional entrepreneur, investor and advisor presentation sections to the existing profile aggregate. The cross-capability application contracts remain a separate gate; this increment does not add tenant, actor, authorization, persistence or API behavior.

See [Profile ownership scope decision gate](../architecture/PROFILE-OWNERSHIP-SCOPE-DECISION.md), [M3.3 cross-repository readiness audit](../architecture/M3-APPLICATION-BOUNDARY-READINESS.md), and [M3.3 hexagonal application boundary design](../architecture/M3-APPLICATION-BOUNDARY-DESIGN.md).

## Planned sequence

### M3.1 — Resolve profile scope
- Obtain product/domain owner decision: subject-global, tenant-scoped or hybrid.
- Confirm canonical subject reference artifact and exact released coordinate.
- Confirm Core/Tenancy tenant context and resource-scope contract.
- Confirm Security trusted actor context and approved subject-binding proof contract.
- Confirm Document evidence-link and authorization integration contract.
- Record privacy, consent, discovery, retention, deletion, audit and migration semantics.

### M3.2 — Define composable extensions (implemented)
- Keep one professional profile as the composition root.
- Model entrepreneur, investor and advisor sections as optional, independently present extensions.
- Permit multiple extensions on one profile; they are not mutually exclusive account types.
- Keep fields descriptive: entrepreneur summary/focus areas/opaque venture references; investor thesis/sectors/stages of interest; advisor summary/expertise/engagement formats.
- Bound and defensively copy section collections; reject duplicate entries and invalid text.
- Profile mutations preserve unrelated sections, increment revision on change, retain sections through archive/restore, and treat identical updates/removals as no-ops.
- References remain opaque strings pending a stable public contract; no referenced capability state is copied.
- No investor suitability, proof of funds, regulated status, legal representation, employment or commitment facts are modeled.

### M3.3 — Application boundary
**Current status: design completed; runtime implementation remains blocked.** The cross-repository audit now verifies source contracts in the separate Identity, Security, Tenancy and Document repositories. Their current root/module POMs remain snapshot-versioned, and profile scope plus membership/actor/evidence integration decisions remain open. See the readiness audit and hexagonal design before adding runtime services.

After those gates are satisfied:
- Define explicit commands/queries and application ports.
- Require trusted actor and tenant context from canonical contracts; never accept caller-supplied IDs as authority.
- Enforce expected revision and no-op semantics.
- Keep repository interfaces internal to the application module.
- Add authorization tests, privacy projection tests and tenant-isolation tests.

Safe interim work is limited to behavior-neutral use-case notes, domain-only invariants and unbound contract-test scenarios; do not add guessed dependency coordinates or Preneur-owned security/tenant types.

### M3.4 — Persistence/API integration
Only after M3.1–M3.3:
- Select one transaction model and persistence ownership strategy.
- Add migrations only after scope, uniqueness, retention and migration source are approved.
- Add API DTOs and projections with explicit field-level visibility and consent.
- Verify cross-tenant isolation, optimistic concurrency, audit/outbox behavior and reconstitution.

## Explicitly out of scope
- Creating separate entrepreneur, investor or advisor accounts.
- Replacing canonical Identity subjects or Security principals.
- Defining tenant membership or trusted actor types inside Preneur.
- Owning venture, opportunity, deal, partnership, employment, document or financial aggregates.
- Investor accreditation, suitability, proof-of-funds, regulated eligibility or legal-capacity determinations.

## Verification
M3.2 adds domain unit tests for simultaneous section composition, no-op/revision behavior, independent removal, archive retention, defensive copies and validation. Application/API/persistence work remains blocked on M3.1 owner decisions. Build/test status must be taken from the corresponding GitHub Actions run, not inferred from authored tests.
