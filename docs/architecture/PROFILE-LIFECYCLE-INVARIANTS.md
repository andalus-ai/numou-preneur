# Profile Lifecycle, Timestamp and Revision Invariants

This note records the domain-level lifecycle audit for the framework-free
`ProfessionalProfile` aggregate and its nested professional assertions.

## Profile creation

- A new profile is ACTIVE and PRIVATE, has no archive timestamp or collections,
  and starts at revision zero.
- `createdAt` and `updatedAt` are the same required instant.
- Profile identity and the canonical subject reference are immutable after creation.

## Mutations

- Every state-changing profile mutation requires a non-null mutation instant
  that is not earlier than the aggregate's current `updatedAt`.
- A successful state change advances the revision exactly once and sets
  `updatedAt` to the supplied mutation instant. `createdAt` is preserved.
- Revision overflow fails rather than wrapping, through `Math.incrementExact`.
- Exact duplicate additions and identical updates/removals are no-ops: they
  return the same aggregate snapshot and do not change revision or timestamps.
  Because no state is changed, no-op operations do not validate the supplied
  mutation instant against the aggregate clock.
- A conflicting reuse of a role or skill code is rejected, not silently
  overwritten. Career history deliberately allows distinct engagements at
  the same organization and position.

## Archive and restore

- Archive and restore are explicit, reversible profile lifecycle transitions.
- Archiving records `archivedAt` and advances revision/time once. Restoring
  clears `archivedAt` and advances revision/time once.
- Repeating the current lifecycle operation is a no-op.
- Archived profiles cannot be edited. Archive is not deletion, identity
  deactivation, or a retention decision.

## Professional assertions

- A new assertion enters the profile only in DECLARED state.
- Assertion lifecycle snapshots can only advance through the allowed state
  machine; claim identity and provenance are immutable across replacements.
- Lifecycle event timestamps cannot be later than the profile mutation instant.
  The profile mutation instant itself must remain monotonic with aggregate
  `updatedAt`.
- Expiry is derived at read time by `statusAt`; it is not a persisted
  transition and does not mutate the profile revision.
- Evidence, issuer authority, reviewer authorization and proofing remain
  external capability responsibilities.

## Audit outcome

The aggregate's current implementation enforces these invariants at its
public mutation boundaries and constructor validation. The accompanying
regression test exercises every state-changing profile mutation family and
checks one-step revision advancement, monotonic update time and preservation
of creation time. It also records the no-op timestamp behavior explicitly.

This audit does not resolve whether profile ownership is subject-global,
tenant-scoped or hybrid. It does not authorize adding tenant identifiers,
actor/principal fields, repositories or application services. Those remain
gated on the scope decision and verified Identity, Security, Tenancy and
Document contracts.


## Hybrid aggregate lifecycle

The approved hybrid model has independent aggregate lifecycles:

- `ProfessionalClaims` owns global skills, career experiences and assertion lifecycle. It has its own identifier, revision, timestamps and reversible archive state.
- `ProfessionalPresentation` owns tenant-local presentation, roles, optional sections and visibility preference. It has its own identifier, revision, timestamps and reversible archive state.
- Mutating one aggregate never increments or changes the other's revision. No implicit cross-aggregate transaction is provided at the domain layer.
- Both aggregates preserve immutable collection snapshots and reject edits after archive. Identical additions/updates are no-ops; successful mutations increment exactly once and require monotonic time.
- Tenant scoping is not represented by caller-provided identifiers in these aggregates. It must be enforced using verified context by the future application and repository boundary.

The original `ProfessionalProfile` is retained only as a compatibility model during migration. New behavior should be added to the split aggregates, not to the legacy aggregate.
