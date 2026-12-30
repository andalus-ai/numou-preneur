package tech.kayys.numou.preneur.domain.profile;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * Subject-global professional claims. It contains no tenant presentation,
 * visibility, principal, actor, evidence bytes, or authorization state.
 * Disclosure and mutation rights are enforced by the application boundary.
 */
public final class ProfessionalClaims {
    private final ProfessionalClaimsId id;
    private final String canonicalSubjectReference;
    private final List<ProfessionalSkill> skills;
    private final List<CareerExperience> experiences;
    private final List<ProfessionalAssertion> assertions;
    private final long revision;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Instant archivedAt;

    private ProfessionalClaims(ProfessionalClaimsId id, String subjectReference,
            List<ProfessionalSkill> skills, List<CareerExperience> experiences,
            List<ProfessionalAssertion> assertions, long revision, Instant createdAt,
            Instant updatedAt, boolean archived) {
        this.id = Objects.requireNonNull(id, "id");
        this.canonicalSubjectReference = required(subjectReference, "canonicalSubjectReference", 200);
        this.skills = List.copyOf(skills);
        this.experiences = List.copyOf(experiences);
        this.assertions = List.copyOf(assertions);
        requireUnique(this.skills.stream().map(ProfessionalSkill::code).toList(), "skill code");
        requireUnique(this.assertions.stream().map(ProfessionalAssertion::id).toList(), "assertion identifier");
        if (revision < 0) throw new IllegalArgumentException("revision cannot be negative");
        this.revision = revision;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt cannot precede createdAt");
        this.archivedAt = archived ? updatedAt : null;
    }

    public static ProfessionalClaims create(ProfessionalClaimsId id, String subjectReference, Instant now) {
        Objects.requireNonNull(now, "now");
        return new ProfessionalClaims(id, subjectReference, List.of(), List.of(), List.of(), 0, now, now, false);
    }

    static ProfessionalClaims restoreSnapshot(ProfessionalClaimsId id, String subjectReference,
            List<ProfessionalSkill> skills, List<CareerExperience> experiences,
            List<ProfessionalAssertion> assertions, long revision, Instant createdAt,
            Instant updatedAt, boolean archived) {
        return new ProfessionalClaims(id, subjectReference, skills, experiences, assertions,
                revision, createdAt, updatedAt, archived);
    }

    public ProfessionalClaims addSkill(ProfessionalSkill skill, Instant now) {
        ensureActive();
        Objects.requireNonNull(skill, "skill");
        ProfessionalSkill existing = skills.stream().filter(x -> x.code().equals(skill.code())).findFirst().orElse(null);
        if (existing != null) {
            if (existing.equals(skill)) return this;
            throw new IllegalArgumentException("A skill with this code already exists");
        }
        List<ProfessionalSkill> next = new ArrayList<>(skills);
        next.add(skill);
        return copy(next, experiences, assertions, now, archived());
    }

    public ProfessionalClaims addExperience(CareerExperience experience, Instant now) {
        ensureActive();
        Objects.requireNonNull(experience, "experience");
        if (experiences.contains(experience)) return this;
        List<CareerExperience> next = new ArrayList<>(experiences);
        next.add(experience);
        return copy(skills, next, assertions, now, archived());
    }

    public ProfessionalClaims addAssertion(ProfessionalAssertion assertion, Instant now) {
        ensureActive();
        Objects.requireNonNull(assertion, "assertion");
        Objects.requireNonNull(now, "now");
        if (assertion.status() != AssertionStatus.DECLARED) {
            throw new IllegalArgumentException("New assertions must enter claims in DECLARED status");
        }
        if (assertion.declaredAt().isAfter(now)) {
            throw new IllegalArgumentException("Assertion declaration cannot be after the mutation time");
        }
        if (assertions.stream().anyMatch(x -> x.id().equals(assertion.id()))) {
            throw new IllegalArgumentException("An assertion with this identifier already exists");
        }
        List<ProfessionalAssertion> next = new ArrayList<>(assertions);
        next.add(assertion);
        return copy(skills, experiences, next, now, archived());
    }

    public ProfessionalClaims replaceAssertion(ProfessionalAssertion assertion, Instant now) {
        ensureActive();
        Objects.requireNonNull(assertion, "assertion");
        Objects.requireNonNull(now, "now");
        List<ProfessionalAssertion> next = new ArrayList<>(assertions);
        int index = -1;
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i).id().equals(assertion.id())) { index = i; break; }
        }
        if (index < 0) throw new IllegalArgumentException("Assertion does not belong to these claims");
        ProfessionalAssertion current = next.get(index);
        if (current.equals(assertion)) return this;
        if (assertion.latestLifecycleAt().isAfter(now) || !assertion.isValidSuccessorOf(current)) {
            throw new IllegalArgumentException("Assertion lifecycle must advance monotonically within the mutation time");
        }
        next.set(index, assertion);
        return copy(skills, experiences, next, now, archived());
    }

    public ProfessionalClaims archive(Instant now) {
        Objects.requireNonNull(now, "now");
        if (archived()) return this;
        validateMutationTime(now);
        return new ProfessionalClaims(id, canonicalSubjectReference, skills, experiences, assertions,
                nextRevision(), createdAt, now, true);
    }

    public ProfessionalClaims restore(Instant now) {
        Objects.requireNonNull(now, "now");
        if (!archived()) return this;
        validateMutationTime(now);
        return new ProfessionalClaims(id, canonicalSubjectReference, skills, experiences, assertions,
                nextRevision(), createdAt, now, false);
    }

    private ProfessionalClaims copy(List<ProfessionalSkill> nextSkills,
            List<CareerExperience> nextExperiences, List<ProfessionalAssertion> nextAssertions,
            Instant now, boolean nextArchived) {
        validateMutationTime(now);
        return new ProfessionalClaims(id, canonicalSubjectReference, nextSkills, nextExperiences,
                nextAssertions, nextRevision(), createdAt, now, nextArchived);
    }

    private void ensureActive() {
        if (archived()) throw new IllegalStateException("Archived claims cannot be edited");
    }

    private void validateMutationTime(Instant now) {
        Objects.requireNonNull(now, "now");
        if (now.isBefore(updatedAt)) throw new IllegalArgumentException("Mutation time cannot precede updatedAt");
    }

    private long nextRevision() { return Math.incrementExact(revision); }

    private static void requireUnique(List<?> values, String label) {
        if (new HashSet<>(values).size() != values.size()) throw new IllegalArgumentException("Duplicate " + label);
    }

    private static String required(String value, String field, int max) {
        Objects.requireNonNull(value, field);
        String normalized = value.trim();
        if (normalized.isBlank() || normalized.length() > max) {
            throw new IllegalArgumentException(field + " must contain 1-" + max + " characters");
        }
        return normalized;
    }

    /**
     * Compares the subject-global claim state while deliberately ignoring aggregate
     * identity and snapshot revision/timestamps. This is a conservative migration
     * reconciliation aid, not a merge operation or a persistence uniqueness check.
     * Archive state and archive timestamp are included so a migration cannot silently
     * discard a lifecycle difference.
     */
    public boolean hasSameClaimStateAs(ProfessionalClaims other) {
        return other != null
                && canonicalSubjectReference.equals(other.canonicalSubjectReference)
                && skills.equals(other.skills)
                && experiences.equals(other.experiences)
                && assertions.equals(other.assertions)
                && Objects.equals(archivedAt, other.archivedAt);
    }

    public ProfessionalClaimsId id() { return id; }
    public String canonicalSubjectReference() { return canonicalSubjectReference; }
    public List<ProfessionalSkill> skills() { return skills; }
    public List<CareerExperience> experiences() { return experiences; }
    public List<ProfessionalAssertion> assertions() { return assertions; }
    public long revision() { return revision; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public boolean archived() { return archivedAt != null; }
    public Instant archivedAt() { return archivedAt; }
}
