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

## Future extensions
Entrepreneur, investor and advisor profiles should be composable extensions associated with one professional profile, not mutually exclusive account types. Add their detailed invariants and APIs only after contracts with Opportunity, Deal, Partnership, Venture, Security and Document are reviewed.
