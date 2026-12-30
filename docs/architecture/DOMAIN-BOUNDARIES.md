# Numou Preneur — Domain Boundaries

## Mission
Numou Preneur owns professional and entrepreneurial presentation: profile, career claims, skills, entrepreneur/investor/advisor profile extensions, portfolio references, preferences, and evidence-backed professional assertions.

## Ownership matrix

| Concern | Owner | Preneur relationship |
|---|---|---|
| Canonical person/organization | Numou Identity | Store opaque canonical subject reference |
| Authentication and authorization | Numou Security | Enforce at application boundary; never infer from profile role |
| Tenant lifecycle/context | Numou Core/Tenancy | Consume trusted tenant context |
| Professional profile and career claims | Numou Preneur | Own |
| Social graph, feeds, messaging | Numou Social | Consume profile projection |
| Opportunity listings and applications | Numou Opportunity | Consume discovery projection |
| Deal negotiation and due diligence | Numou Deal | Reference profile/credential evidence |
| Partnership arrangements | Numou Partnership | Own actual party roles and arrangements |
| Venture lifecycle | Numou Venture | Own venture and participation history |
| Employment and payroll | Numou Workforce | Own employment relationship |
| Credential proofing/security verification | Numou Security or qualified issuer integration | Store typed outcomes/evidence references only |
| Documents and evidence storage | Numou Document | Store references, not file bytes or duplicate document lifecycle |

## Core invariants
1. A professional profile references, but does not create, a canonical identity subject.
2. A subject can present multiple professional roles simultaneously.
3. A profile role is descriptive, never an authorization grant or legal appointment.
4. Investor interest/capacity is a claim until separately verified and contractually committed.
5. Career and skill statements must distinguish self-declared data from verified evidence in the full target model.
6. Visibility is a presentation preference, not access control.
7. A profile can be archived independently of canonical identity and historical venture records.
8. Discovery projections must honor visibility, consent, source permissions and retention policies.
9. No domain object owns another capability's aggregate or persistence state.

## Initial implementation scope
The first implementation establishes a framework-free profile aggregate, typed profile identifiers, descriptive roles, skills, career experience and visibility preferences. It deliberately excludes persistence, REST, search, social interactions, credential verification, investor suitability, deal and partnership behavior.

## Professional assertions
- Preneur owns the claim statement, category, provenance classification, assertion lifecycle and opaque source/decision references.
- Provenance (SELF_DECLARED, ORGANIZATION_ATTESTATION, DOCUMENT_REFERENCE, PUBLIC_REGISTRY) records origin, not truth.
- A claim starts as DECLARED; submission is distinct from verification. Verification and rejection require an external decision reference.
- Verification authority, reviewer identity, evidence bytes, issuer registry, document access control and legal qualification rules remain outside Preneur.
- Verified assertions may have an expiry instant; consumers must use the time-aware status when presenting or relying on a claim.
- Rejection and revocation are distinct outcomes. Revocation requires a prior verification.
- Assertion categories describe entrepreneur, investor and advisor experience; they do not establish investment capacity, proof of funds, regulated status, legal authority, employment, or contractual commitment.
- Source and decision references are opaque references, not embedded documents or proof of authorization.
- Public projections must apply field-level visibility, consent, source permissions and sensitivity policies before exposing assertion statements or references.

## Composable professional sections
- One ProfessionalProfile may independently contain entrepreneur, investor and advisor presentation sections at the same time.
- These sections are optional descriptive presentation data, not account types, business relationships or permissions.
- Entrepreneur section fields describe summary, focus areas and opaque venture references; Venture remains authoritative for venture lifecycle, participation and ownership.
- Investor section fields describe a thesis and sectors/stages of interest; they must not encode proof of funds, capital commitments, suitability, accreditation or regulated eligibility.
- Advisor section fields describe summary, expertise areas and engagement formats; they do not establish an appointment, license, employment or engagement contract.
- Section references remain opaque until the referenced capability publishes a stable public contract. Never infer type or ownership from string shape.
- Adding, replacing or removing a section is an aggregate mutation: preserve other sections, enforce active-profile lifecycle and revision/time invariants, and treat identical updates/removals as no-ops.
- The sections do not change the unresolved global-versus-tenant profile ownership decision and introduce no tenant, principal, actor, persistence or authorization concepts.

## Profile composition and scope gate
- Entrepreneur, investor and advisor sections are optional composable extensions of one professional profile; they are not mutually exclusive account types.
- The hybrid ownership split is approved: `ProfessionalClaims` owns subject-global skills, career claims and assertions; `ProfessionalPresentation` owns tenant-local presentation, descriptive roles, composable sections and visibility preferences. The legacy `ProfessionalProfile` is compatibility-only during migration. Do not add tenant IDs, principal IDs, actor IDs, application services, repository ports or persistence until trusted contracts are explicit.
- Identity owns canonical Person/Organization subjects and typed subject references; Security owns principals, trusted actor context and principal-to-subject binding lifecycle; Core/Tenancy owns tenant lifecycle, context and membership; Document owns evidence document lifecycle and evidence links.
- A subject reference, principal binding, tenant membership, profile role and verified assertion are distinct facts and must never be conflated.
- Follow [PROFILE-OWNERSHIP-SCOPE-DECISION.md](PROFILE-OWNERSHIP-SCOPE-DECISION.md) for the approved split and remaining integration gates. See [PROFILE-LIFECYCLE-INVARIANTS.md](PROFILE-LIFECYCLE-INVARIANTS.md) for the aggregate's timestamp, revision, assertion and archive/restore contract.

## Future extensions
Detailed extension APIs and authorization workflows remain gated on contracts with Opportunity, Deal, Partnership, Venture, Security, Identity, Core/Tenancy and Document.


## Approved hybrid aggregate split
- `ProfessionalClaims` is the subject-global aggregate for skills, career experiences and assertions; it contains no tenant presentation or visibility fields.
- `ProfessionalPresentation` is the tenant-local aggregate for display name, headline, biography, descriptive roles, entrepreneur/investor/advisor sections and visibility preference; it contains no claims or evidence.
- The aggregates share an opaque canonical subject reference but have distinct aggregate IDs, revisions, lifecycles and persistence identities.
- The domain deliberately does not accept a caller-supplied tenant identifier. A future application adapter must derive tenant scope from the verified Core/Tenancy context and enforce isolation on every read/write.
- The previous `ProfessionalProfile` remains temporarily for compatibility; new capabilities must target the split aggregates. No silent in-place nullable-tenant migration is permitted.
- Cross-aggregate atomicity, synchronization, migration, authorization, consent and disclosure are not implemented by these domain objects.
