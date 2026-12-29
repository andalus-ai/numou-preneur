package tech.kayys.numou.preneur.domain.profile;

import java.time.Instant;
import java.util.Objects;

/**
 * A professional claim and its provenance/verification lifecycle.
 * References are opaque; evidence bytes, issuer identity, and reviewer authorization
 * are owned by their respective capabilities and adapters.
 */
public final class ProfessionalAssertion {
    private final ProfessionalAssertionId id;
    private final ProfessionalAssertionKind kind;
    private final String statement;
    private final AssertionProvenance provenance;
    private final String sourceReference;
    private final AssertionStatus status;
    private final Instant declaredAt;
    private final Instant submittedAt;
    private final Instant verifiedAt;
    private final Instant rejectedAt;
    private final Instant expiresAt;
    private final Instant revokedAt;
    private final String decisionReference;

    private ProfessionalAssertion(ProfessionalAssertionId id, ProfessionalAssertionKind kind,
            String statement, AssertionProvenance provenance, String sourceReference,
            AssertionStatus status, Instant declaredAt, Instant submittedAt,
            Instant verifiedAt, Instant rejectedAt, Instant expiresAt, Instant revokedAt, String decisionReference) {
        this.id = Objects.requireNonNull(id, "id");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.statement = required(statement, "statement", 1_000);
        this.provenance = Objects.requireNonNull(provenance, "provenance");
        this.sourceReference = optional(sourceReference, 300);
        if (provenance != AssertionProvenance.SELF_DECLARED && this.sourceReference == null) {
            throw new IllegalArgumentException("Non-self-declared assertions require a source reference");
        }
        this.status = Objects.requireNonNull(status, "status");
        this.declaredAt = Objects.requireNonNull(declaredAt, "declaredAt");
        this.submittedAt = submittedAt;
        this.verifiedAt = verifiedAt;
        this.rejectedAt = rejectedAt;
        this.expiresAt = expiresAt;
        this.revokedAt = revokedAt;
        this.decisionReference = optional(decisionReference, 300);
        if (submittedAt != null && submittedAt.isBefore(declaredAt)) {
            throw new IllegalArgumentException("submittedAt cannot precede declaredAt");
        }
        if (verifiedAt != null && (submittedAt == null || verifiedAt.isBefore(submittedAt))) {
            throw new IllegalArgumentException("verifiedAt must be on or after submittedAt");
        }
        if (expiresAt != null && (verifiedAt == null || !expiresAt.isAfter(verifiedAt))) {
            throw new IllegalArgumentException("expiresAt must be after verifiedAt");
        }
        validateStateShape();
    }

    private void validateStateShape() {
        switch (status) {
            case DECLARED -> {
                if (submittedAt != null || verifiedAt != null || rejectedAt != null
                        || expiresAt != null || revokedAt != null || decisionReference != null) {
                    throw new IllegalArgumentException("Declared assertions cannot contain later lifecycle data");
                }
            }
            case SUBMITTED -> {
                if (verifiedAt != null || rejectedAt != null || expiresAt != null
                        || revokedAt != null || decisionReference != null) {
                    throw new IllegalArgumentException("Submitted assertions cannot contain decision data");
                }
            }
            case VERIFIED -> {
                if (verifiedAt == null || rejectedAt != null || revokedAt != null
                        || decisionReference == null) {
                    throw new IllegalArgumentException("Verified assertions require only verification decision data");
                }
            }
            case REJECTED -> {
                if (rejectedAt == null || verifiedAt != null || expiresAt != null
                        || revokedAt != null || decisionReference == null) {
                    throw new IllegalArgumentException("Rejected assertions require only rejection decision data");
                }
            }
            case REVOKED -> {
                if (verifiedAt == null || revokedAt == null || rejectedAt != null
                        || decisionReference == null
                        || (expiresAt != null && !revokedAt.isBefore(expiresAt))) {
                    throw new IllegalArgumentException("Revoked assertions require a valid revocation after verification and before expiry");
                }
            }
            case EXPIRED -> throw new IllegalArgumentException("EXPIRED is derived by statusAt and cannot be persisted as a lifecycle state");
        }
    }

    public static ProfessionalAssertion declare(ProfessionalAssertionId id, ProfessionalAssertionKind kind,
            String statement, AssertionProvenance provenance, String sourceReference, Instant now) {
        return new ProfessionalAssertion(id, kind, statement, provenance, sourceReference,
                AssertionStatus.DECLARED, now, null, null, null, null, null, null);
    }

    public ProfessionalAssertion submit(Instant now) {
        if (status != AssertionStatus.DECLARED) throw new IllegalStateException("Only declared assertions can be submitted");
        Objects.requireNonNull(now, "now");
        if (now.isBefore(declaredAt)) throw new IllegalArgumentException("Submission cannot precede declaration");
        return copy(AssertionStatus.SUBMITTED, now, null, null, null, null, null);
    }

    public ProfessionalAssertion verify(String decisionReference, Instant now, Instant expiresAt) {
        if (status != AssertionStatus.SUBMITTED) throw new IllegalStateException("Only submitted assertions can be verified");
        Objects.requireNonNull(now, "now");
        if (now.isBefore(submittedAt)) throw new IllegalArgumentException("Verification cannot precede submission");
        return copy(AssertionStatus.VERIFIED, submittedAt, now, null, expiresAt, null,
                required(decisionReference, "decisionReference", 300));
    }

    public ProfessionalAssertion reject(String decisionReference, Instant now) {
        if (status != AssertionStatus.SUBMITTED) throw new IllegalStateException("Only submitted assertions can be rejected");
        Objects.requireNonNull(now, "now");
        if (now.isBefore(submittedAt)) throw new IllegalArgumentException("Decision cannot precede submission");
        return copy(AssertionStatus.REJECTED, submittedAt, null, now, null, null,
                required(decisionReference, "decisionReference", 300));
    }

    public ProfessionalAssertion revoke(String decisionReference, Instant now) {
        if (status != AssertionStatus.VERIFIED) throw new IllegalStateException("Only verified assertions can be revoked");
        Objects.requireNonNull(now, "now");
        if (now.isBefore(verifiedAt)) throw new IllegalArgumentException("Revocation cannot precede verification");
        if (expiresAt != null && !now.isBefore(expiresAt)) {
            throw new IllegalStateException("Expired assertions cannot be revoked");
        }
        return copy(AssertionStatus.REVOKED, submittedAt, verifiedAt, null, expiresAt, now,
                required(decisionReference, "decisionReference", 300));
    }

    public AssertionStatus statusAt(Instant now) {
        Objects.requireNonNull(now, "now");
        if (status == AssertionStatus.VERIFIED && expiresAt != null && !now.isBefore(expiresAt)) {
            return AssertionStatus.EXPIRED;
        }
        return status;
    }

    /**
     * Returns whether another lifecycle snapshot represents this same immutable claim.
     * Lifecycle timestamps and decision metadata may change; claim identity and provenance may not.
     */
    boolean hasSameClaimAs(ProfessionalAssertion other) {
        return other != null
                && id.equals(other.id)
                && kind == other.kind
                && statement.equals(other.statement)
                && provenance == other.provenance
                && Objects.equals(sourceReference, other.sourceReference)
                && declaredAt.equals(other.declaredAt);
    }

    /**
     * Lifecycle snapshots may only advance along the supported state machine.
     * A replacement cannot roll a claim back to an earlier state or change a terminal decision.
     */
    boolean isValidSuccessorOf(ProfessionalAssertion previous) {
        if (previous == null || !hasSameClaimAs(previous)) return false;
        return switch (previous.status) {
            case DECLARED -> status == AssertionStatus.SUBMITTED;
            case SUBMITTED -> (status == AssertionStatus.VERIFIED || status == AssertionStatus.REJECTED)
                    && Objects.equals(submittedAt, previous.submittedAt);
            case VERIFIED -> status == AssertionStatus.REVOKED
                    && Objects.equals(submittedAt, previous.submittedAt)
                    && Objects.equals(verifiedAt, previous.verifiedAt)
                    && Objects.equals(expiresAt, previous.expiresAt)
                    && revokedAt != null && !revokedAt.isBefore(previous.verifiedAt);
            case REJECTED, REVOKED, EXPIRED -> false;
        };
    }

    Instant latestLifecycleAt() {
        if (revokedAt != null) return revokedAt;
        if (rejectedAt != null) return rejectedAt;
        if (verifiedAt != null) return verifiedAt;
        if (submittedAt != null) return submittedAt;
        return declaredAt;
    }

    private ProfessionalAssertion copy(AssertionStatus nextStatus, Instant nextSubmittedAt,
            Instant nextVerifiedAt, Instant nextRejectedAt, Instant nextExpiresAt,
            Instant nextRevokedAt, String nextDecisionReference) {
        return new ProfessionalAssertion(id, kind, statement, provenance, sourceReference,
                nextStatus, declaredAt, nextSubmittedAt, nextVerifiedAt, nextRejectedAt,
                nextExpiresAt, nextRevokedAt, nextDecisionReference);
    }

    private static String required(String value, String field, int max) {
        Objects.requireNonNull(value, field);
        String normalized = value.trim();
        if (normalized.isBlank() || normalized.length() > max) {
            throw new IllegalArgumentException(field + " must contain 1-" + max + " characters");
        }
        return normalized;
    }

    private static String optional(String value, int max) {
        if (value == null) return null;
        String normalized = value.trim();
        if (normalized.isEmpty()) return null;
        if (normalized.length() > max) throw new IllegalArgumentException("Value exceeds " + max + " characters");
        return normalized;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ProfessionalAssertion that)) return false;
        return id.equals(that.id) && kind == that.kind && statement.equals(that.statement)
                && provenance == that.provenance && Objects.equals(sourceReference, that.sourceReference)
                && status == that.status && declaredAt.equals(that.declaredAt)
                && Objects.equals(submittedAt, that.submittedAt) && Objects.equals(verifiedAt, that.verifiedAt)
                && Objects.equals(rejectedAt, that.rejectedAt) && Objects.equals(expiresAt, that.expiresAt)
                && Objects.equals(revokedAt, that.revokedAt)
                && Objects.equals(decisionReference, that.decisionReference);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, kind, statement, provenance, sourceReference, status,
                declaredAt, submittedAt, verifiedAt, rejectedAt, expiresAt, revokedAt, decisionReference);
    }

    public ProfessionalAssertionId id() { return id; }
    public ProfessionalAssertionKind kind() { return kind; }
    public String statement() { return statement; }
    public AssertionProvenance provenance() { return provenance; }
    public String sourceReference() { return sourceReference; }
    public AssertionStatus status() { return status; }
    public Instant declaredAt() { return declaredAt; }
    public Instant submittedAt() { return submittedAt; }
    public Instant verifiedAt() { return verifiedAt; }
    public Instant rejectedAt() { return rejectedAt; }
    public Instant expiresAt() { return expiresAt; }
    public Instant revokedAt() { return revokedAt; }
    public String decisionReference() { return decisionReference; }
}
