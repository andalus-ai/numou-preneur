# Numou Preneur Contributor Guidance

Complement the Numou Core guidance at https://github.com/andalus-ai/numu/blob/main/AGENTS.md.

## Mission and ownership
- Own professional and entrepreneurial profile information: career and experience claims, skills/expertise, entrepreneur/investor/advisor profile extensions, professional portfolio references, collaboration preferences, and evidence-backed professional assertions.
- Do not own canonical person/organization identity, authentication, authorization policy, tenant lifecycle, social graph/feed/messaging, opportunity listings, deal negotiation, partnership contracts, venture lifecycle, workforce employment, or financial commitments.
- Reference canonical subjects through an opaque canonical subject reference supplied by Numou Identity. Never create a parallel Person, Organization, User, principal, credential, or tenant model.
- A profile role is descriptive, not an authorization grant, employment relationship, legal capacity, partner appointment, investor qualification, or contractual commitment.
- Investor interest/capacity claims are not investment offers, commitments, proof of funds, suitability determinations, or regulatory eligibility.
- Distinguish self-declared, organization-confirmed, document-evidenced, independently verified, expired, rejected and revoked states.

## Architecture
- Keep domain code framework-free and persistence-free.
- The approved Preneur scope is hybrid: `ProfessionalClaims` owns subject-global skills/career/assertions; `ProfessionalPresentation` owns tenant-local presentation/roles/sections/visibility. Treat the original `ProfessionalProfile` as compatibility-only during migration; add new behavior to the split aggregates.
- Follow `docs/architecture/PROFESSIONAL-CLAIMS-DEDUPLICATION.md` for subject-global uniqueness, conservative legacy snapshot reconciliation, presentation isolation, and migration idempotency; enforce cross-aggregate uniqueness at the future application/persistence boundary, never inside an individual aggregate.
- Use domain -> application -> public contract/SPI -> adapters dependency direction.
- Do not depend on another capability's private implementation, persistence model, database tables or internal classes.
- Use shared Numou primitives and canonical contracts when verified; do not invent duplicate Money, tenant context, actor context, event envelope or identity lifecycle abstractions.
- Cross-capability integrations use explicit versioned contracts and events. Avoid synchronous fan-out for discovery; consumers should build privacy-aware projections.
- Keep jurisdictional, regulatory, industry and religious policies optional, versioned and owned by their appropriate capabilities. Preneur is neutral by default.
- No-op updates must not create revisions/events. Mutations require explicit time and expected revision where concurrency matters.
- Profile visibility never replaces authorization. Every read/write must enforce trusted tenant/actor context and policy at the application boundary.

## Privacy and lifecycle
- Collect only data needed for a stated profile purpose.
- Sensitive investor information and private evidence must never become public through profile publication or search indexing.
- Portfolio entries and venture/project references must respect source-domain permissions and confidentiality.
- Profile archival/deletion is distinct from canonical identity deletion and must respect retention and audit obligations.
- Do not log private contact data, sensitive financial claims, identity evidence or confidential portfolio content. Use synthetic test data.

## Engineering
- Inspect existing Numou contracts and consumers before adding dependencies or adapters.
- Preserve published artifact coordinates and public behavior unless a migration is explicitly planned.
- Add tests for validation, lifecycle transitions, revision behavior and reconstitution.
- Do not add persistence/API/runtime modules until transaction, authorization, tenant scope, migration and compatibility contracts are explicit.
- Report tests actually run. Do not claim compilation, publication, deployment or production readiness without evidence.
- Do not merge PRs or make destructive changes without explicit authorization.


## Application boundary and use-case contracts
- Read [Application Use-Case, Authorization and Concurrency Contracts](docs/architecture/APPLICATION-USE-CASE-CONTRACTS.md) before introducing application services, repository ports, idempotency, outbox, concurrency handling, or transport adapters.
- Treat the document as a design specification only; do not create application/persistence modules until its release and owner-approval gates are met.

## Cross-capability integration gate
- Read [M3.7 Cross-Capability Contract Readiness](docs/architecture/M3-7-CROSS-CAPABILITY-CONTRACT-READINESS.md) before introducing Identity, Security, Core/Tenancy or Document dependencies, application ports, persistence, or evidence integrations.
- Do not add cross-repository `0.1.0-SNAPSHOT` dependencies as a substitute for stable released contracts and clean-consumer verification.


## Tenancy membership and subject mapping gate
- Read [M3.10 Tenancy Membership and Canonical Subject Mapping Audit](docs/architecture/M3-10-TENANCY-MEMBERSHIP-SUBJECT-MAPPING-AUDIT.md) before implementing tenant membership checks or resolving Identity subjects to Tenancy users.
- Never equate canonical subject UUIDs with Foundation `UserRef`, Security principal IDs or actor IDs. Do not create a Preneur-owned mapping or call Tenancy repository ports directly.
- Membership state is not resource authorization. Require the approved Identity/Security/Tenancy mapping and application authorization contracts, stable artifacts and clean-consumer verification first.
