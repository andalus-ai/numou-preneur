# M1 — Professional profile lifecycle

## Goal
Add reversible lifecycle behavior to the professional profile aggregate without introducing an unverified Identity, Security, or Core/Tenancy integration.

## Included
- Explicit `ACTIVE` and `ARCHIVED` profile states.
- Archive timestamp invariant: present exactly while archived.
- Reversible restore operation; archive/restore retain profile data and do not delete the record.
- Archived profiles cannot be edited until restored.
- Display-name updates with the same explicit timestamp, monotonic revision, and no-op rules as other mutations.
- Unit tests for archive/restore, retained data, edit guard, idempotent lifecycle calls, and mutation-time ordering.

## Boundary findings verified against current repositories
- Identity owns canonical Person/Organization subjects and exposes a domain `SubjectReference`; the separate `numou-identity-contract` artifact is documented but its published wire class/package is not yet present in the inspected repository snapshot.
- Security principal identity is not currently bound to canonical Identity subjects by a verified public contract.
- Core/Tenancy currently uses Foundation `UserRef(UUID)` for tenant membership; source does not approve equivalence with Identity `SubjectId` or Security `PrincipalId`.
- Core/Tenancy's current membership actor fields are not a sufficient trusted actor contract for Preneur profile authorization.

## Explicitly deferred
- Application services and profile ownership authorization.
- Tenant-scoped profile persistence, repository ports, optimistic-lock persistence adapters.
- REST/gRPC endpoints, search indexing, events and social graph integration.
- Investor/advisor verification and professional assertions.
- Any mapping between Preneur profiles, Identity subjects, Security principals, or Core/Tenancy membership IDs.

## Safety and lifecycle semantics
- Archive is a reversible product lifecycle state, not deletion, legal erasure, or retention expiry.
- Profile visibility remains a presentation preference and is not an authorization control.
- The canonical subject reference remains opaque; Preneur must not parse or infer identity from UUIDs, contact data, usernames, or principal identifiers.
- No application adapter may trust a caller-supplied actor string as proof of identity or authorization.

## Acceptance criteria
- Domain remains framework-free.
- Archived profiles retain their data and cannot be edited until restored.
- Archive/restore are idempotent when already in the requested state.
- Every state transition advances revision once and requires a non-decreasing explicit timestamp.
- Tests are authored; execution remains pending the configured Maven/CI environment.

## Next implementation gate
Before implementing application use cases, coordinate the typed canonical subject-reference artifact with Identity, obtain a trusted actor/authorization contract from Security, and obtain an explicit decision on whether Preneur profiles are global or tenant-scoped. Then add application ports and repository semantics against those approved contracts.
