# M0 — Professional Profile Domain Foundation

## Goal
Establish the first tested domain slice without prematurely selecting persistence, API, tenant-context or authorization implementations.

## Included
- Framework-free ProfessionalProfile aggregate.
- Distinct ProfessionalProfileId; canonical subject remains an opaque Numou Identity reference.
- Descriptive multi-role profile classifications.
- Skill and career-experience value objects.
- Profile visibility preference.
- Validation, defensive collection copies, explicit mutation time and monotonic revision.
- Unit tests for creation, multiple roles, duplicate skills, no-op updates and career date invariants.

## Explicitly excluded
Authentication, authorization, tenant resolution, persistence, migrations, REST/gRPC APIs, event publication, investor capacity verification, credentials proofing, social graph, opportunity, deal, partnership, venture and workforce lifecycle.

## Acceptance criteria
- Domain module has no runtime/framework dependencies.
- Invalid state is rejected at construction/mutation boundaries.
- A no-op mutation returns the same aggregate and does not advance revision.
- Mutations require explicit time and cannot move aggregate time backwards.
- Exposed collections are immutable snapshots.
- Unit tests pass in the configured Numou Maven environment.
- README, AGENTS and boundary docs explain ownership and limitations.

## Next milestone
M1 adds application use cases only after the published Numou Identity subject-reference, trusted tenant/actor context, authorization and repository transaction contracts are verified. It then adds entrepreneur/investor/advisor extensions with explicit provenance and verification states.
