# M3 — Profile composition and ownership scope

## Goal
Prepare composable entrepreneur, investor and advisor profile extensions without creating separate account types or crossing Identity, Security, Core/Tenancy, Document or business-capability ownership.

## Current result
M3 begins with a decision gate, not new runtime types. The current cross-capability guidance establishes important boundaries but does not yet provide a verified, released end-to-end contract set for Preneur application operations.

See [Profile ownership scope decision gate](../architecture/PROFILE-OWNERSHIP-SCOPE-DECISION.md).

## Planned sequence

### M3.1 — Resolve profile scope
- Obtain product/domain owner decision: subject-global, tenant-scoped or hybrid.
- Confirm canonical subject reference artifact and exact released coordinate.
- Confirm Core/Tenancy tenant context and resource-scope contract.
- Confirm Security trusted actor context and approved subject-binding proof contract.
- Confirm Document evidence-link and authorization integration contract.
- Record privacy, consent, discovery, retention, deletion, audit and migration semantics.

### M3.2 — Define composable extensions
After M3.1 approval:
- Keep one professional profile as the composition root.
- Model entrepreneur, investor and advisor sections as optional, independently present extensions.
- Permit multiple extensions on one profile; do not encode them as mutually exclusive account types.
- Keep claims descriptive and provenance-aware.
- Use references to Venture, Opportunity, Deal, Partnership, Workforce and Document records; do not copy their authoritative lifecycle or financial/legal state.
- Do not model investor suitability, proof of funds, regulated status, legal representation or commitment as profile facts.

### M3.3 — Application boundary
Only after the trusted contracts are available:
- Define explicit commands/queries and application ports.
- Require trusted actor and tenant context from canonical contracts; never accept caller-supplied IDs as authority.
- Enforce expected revision and no-op semantics.
- Keep repository interfaces internal to the application module.
- Add authorization tests, privacy projection tests and tenant-isolation tests.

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
This documentation-only milestone does not claim compilation or tests. The current M2 draft PR remains the source branch; M3 runtime implementation is blocked on the owner decisions listed above.
