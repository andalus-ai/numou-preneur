# M2 — Professional assertions and provenance

## Goal
Represent entrepreneur, investor, advisor and other professional claims without conflating self-declaration, evidence provenance, independent verification, or legal/financial commitments.

## Included
- Assertion categories for entrepreneur, investor, advisor experience, qualifications and awards.
- Provenance classification: self-declared, organization attestation, document reference, public registry.
- Explicit lifecycle: declared -> submitted -> verified or rejected; verified assertions may be revoked.
- Optional verification expiry, exposed through a time-aware status calculation.
- Opaque source and decision references; no evidence bytes or issuer identity duplicated in Preneur.
- Profile aggregate ownership of assertions, duplicate-ID protection and revision tracking.
- Tests for provenance requirements, state transitions, expiry, rejection, revocation, profile ownership and archived-profile edit protection.

## Important semantics
- Provenance records where a claim came from; it does not establish that the claim is true.
- A self-declared claim is never automatically verified.
- A verified status records a decision reference but does not itself prove that the reviewer was authorized. The application boundary must enforce the verification authority contract.
- An expired assertion is not silently treated as verified; consumers must evaluate status at the time of use.
- A claim about investment experience/capacity is not proof of funds, a securities qualification, investment suitability, an offer, or a commitment.
- Entrepreneur/advisor experience is not proof of legal appointment, partnership, employment, or representative authority.
- Evidence files, document lifecycle and access control belong to Numou Document or the qualified evidence provider. Identity/issuer verification and reviewer authorization belong to their authoritative capabilities.
- Preneur must not publish private assertion statements or evidence references without consent and source-policy checks.

## Explicitly deferred
- Application services and trusted actor/tenant authorization.
- External credential verification, registry adapters and document storage.
- Investor accreditation, suitability, proof-of-funds or regulatory determinations.
- Search/social projections and public profile APIs.
- Separate entrepreneur/investor/advisor aggregate roots; the current model keeps assertions composable under one professional profile.

## Verification
Tests are authored but have not yet been executed in this environment. CI must verify Maven parent resolution, compilation and domain tests before this milestone is considered build-verified.

## Next gate
The next implementation increment should establish a decision record for profile ownership scope (global subject-owned versus tenant-scoped presentation), then inspect the current Security trusted actor contract and Core/Tenancy owner decisions before introducing application use cases, repository ports or authorization adapters.
