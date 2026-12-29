package tech.kayys.numou.preneur.domain.profile;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Objects;

/**
 * Professional profile aggregate. The subject reference is opaque and supplied by
 * Numou Identity; this aggregate does not create or own the referenced subject.
 */
public final class ProfessionalProfile {
    private final ProfessionalProfileId id;
    private final String canonicalSubjectReference;
    private final String displayName;
    private final String headline;
    private final String biography;
    private final ProfileVisibility visibility;
    private final ProfileStatus status;
    private final Instant archivedAt;
    private final List<ProfessionalRole> roles;
    private final List<ProfessionalSkill> skills;
    private final List<CareerExperience> experiences;
    private final List<ProfessionalAssertion> assertions;
    private final EntrepreneurProfileSection entrepreneurSection;
    private final InvestorProfileSection investorSection;
    private final AdvisorProfileSection advisorSection;
    private final long revision;
    private final Instant createdAt;
    private final Instant updatedAt;

    private ProfessionalProfile(ProfessionalProfileId id, String subjectReference, String displayName,
            String headline, String biography, ProfileVisibility visibility, ProfileStatus status,
            Instant archivedAt, List<ProfessionalRole> roles, List<ProfessionalSkill> skills,
            List<CareerExperience> experiences, List<ProfessionalAssertion> assertions,
            EntrepreneurProfileSection entrepreneurSection, InvestorProfileSection investorSection,
            AdvisorProfileSection advisorSection, long revision, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.canonicalSubjectReference = required(subjectReference, "canonicalSubjectReference", 200);
        this.displayName = required(displayName, "displayName", 160);
        this.headline = optional(headline, 220);
        this.biography = optional(biography, 4_000);
        this.visibility = Objects.requireNonNull(visibility, "visibility");
        this.status = Objects.requireNonNull(status, "status");
        this.archivedAt = archivedAt;
        if ((status == ProfileStatus.ARCHIVED) != (archivedAt != null)) {
            throw new IllegalArgumentException("archivedAt must be present exactly when profile is archived");
        }
        this.roles = List.copyOf(roles);
        this.skills = List.copyOf(skills);
        this.experiences = List.copyOf(experiences);
        this.assertions = List.copyOf(assertions);
        requireUnique(this.roles.stream().map(ProfessionalRole::code).toList(), "role code");
        requireUnique(this.skills.stream().map(ProfessionalSkill::code).toList(), "skill code");
        requireUnique(this.assertions.stream().map(ProfessionalAssertion::id).toList(), "assertion identifier");
        this.entrepreneurSection = entrepreneurSection;
        this.investorSection = investorSection;
        this.advisorSection = advisorSection;
        if (revision < 0) throw new IllegalArgumentException("revision cannot be negative");
        this.revision = revision;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt cannot precede createdAt");
        if (archivedAt != null && (archivedAt.isBefore(createdAt) || archivedAt.isAfter(updatedAt))) {
            throw new IllegalArgumentException("archivedAt must be between createdAt and updatedAt");
        }
    }

    public static ProfessionalProfile create(ProfessionalProfileId id, String subjectReference,
            String displayName, Instant now) {
        return new ProfessionalProfile(id, subjectReference, displayName, null, null,
                ProfileVisibility.PRIVATE, ProfileStatus.ACTIVE, null, List.of(), List.of(), List.of(), List.of(), null, null, null, 0, now, now);
    }

    public ProfessionalProfile updateDisplayName(String next, Instant now) {
        ensureActive();
        String normalized = required(next, "displayName", 160);
        if (displayName.equals(normalized)) return this;
        return copy(normalized, headline, biography, visibility, roles, skills, experiences, assertions, entrepreneurSection, investorSection, advisorSection, now);
    }

    public ProfessionalProfile updatePresentation(String headline, String biography, Instant now) {
        ensureActive();
        String nextHeadline = optional(headline, 220);
        String nextBiography = optional(biography, 4_000);
        if (Objects.equals(this.headline, nextHeadline) && Objects.equals(this.biography, nextBiography)) return this;
        return copy(displayName, nextHeadline, nextBiography, visibility, roles, skills, experiences, assertions, entrepreneurSection, investorSection, advisorSection, now);
    }

    public ProfessionalProfile changeVisibility(ProfileVisibility next, Instant now) {
        ensureActive();
        Objects.requireNonNull(next, "next");
        if (visibility == next) return this;
        return copy(displayName, headline, biography, next, roles, skills, experiences, assertions, entrepreneurSection, investorSection, advisorSection, now);
    }

    public ProfessionalProfile addRole(ProfessionalRole role, Instant now) {
        ensureActive();
        Objects.requireNonNull(role, "role");
        ProfessionalRole existing = roles.stream()
                .filter(candidate -> candidate.code().equals(role.code()))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            if (existing.equals(role)) return this;
            throw new IllegalArgumentException("A role with this code already exists");
        }
        List<ProfessionalRole> next = new ArrayList<>(roles);
        next.add(role);
        return copy(displayName, headline, biography, visibility, next, skills, experiences, assertions, entrepreneurSection, investorSection, advisorSection, now);
    }

    public ProfessionalProfile addSkill(ProfessionalSkill skill, Instant now) {
        ensureActive();
        Objects.requireNonNull(skill, "skill");
        ProfessionalSkill existing = skills.stream()
                .filter(candidate -> candidate.code().equals(skill.code()))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            if (existing.equals(skill)) return this;
            throw new IllegalArgumentException("A skill with this code already exists");
        }
        List<ProfessionalSkill> next = new ArrayList<>(skills);
        next.add(skill);
        return copy(displayName, headline, biography, visibility, roles, next, experiences, assertions, entrepreneurSection, investorSection, advisorSection, now);
    }

    public ProfessionalProfile addExperience(CareerExperience experience, Instant now) {
        ensureActive();
        Objects.requireNonNull(experience, "experience");
        if (experiences.contains(experience)) return this;
        List<CareerExperience> next = new ArrayList<>(experiences);
        next.add(experience);
        return copy(displayName, headline, biography, visibility, roles, skills, next, assertions, entrepreneurSection, investorSection, advisorSection, now);
    }

    public ProfessionalProfile addAssertion(ProfessionalAssertion assertion, Instant now) {
        ensureActive();
        Objects.requireNonNull(assertion, "assertion");
        if (assertion.status() != AssertionStatus.DECLARED) {
            throw new IllegalArgumentException("New assertions must enter the profile in DECLARED status");
        }
        if (assertion.declaredAt().isAfter(Objects.requireNonNull(now, "now"))) {
            throw new IllegalArgumentException("Assertion declaration cannot be after the profile mutation time");
        }
        if (assertions.stream().anyMatch(existing -> existing.id().equals(assertion.id()))) {
            throw new IllegalArgumentException("An assertion with this identifier already exists");
        }
        List<ProfessionalAssertion> next = new ArrayList<>(assertions);
        next.add(assertion);
        return copy(displayName, headline, biography, visibility, roles, skills, experiences, next, entrepreneurSection, investorSection, advisorSection, now);
    }

    public ProfessionalProfile replaceAssertion(ProfessionalAssertion assertion, Instant now) {
        ensureActive();
        Objects.requireNonNull(assertion, "assertion");
        List<ProfessionalAssertion> next = new ArrayList<>(assertions);
        int index = -1;
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i).id().equals(assertion.id())) { index = i; break; }
        }
        if (index < 0) throw new IllegalArgumentException("Assertion does not belong to this profile");
        ProfessionalAssertion current = next.get(index);
        if (current.equals(assertion)) return this;
        Objects.requireNonNull(now, "now");
        if (assertion.latestLifecycleAt().isAfter(now)) {
            throw new IllegalArgumentException("Assertion lifecycle event cannot be after the profile mutation time");
        }
        if (!assertion.isValidSuccessorOf(current)) {
            throw new IllegalArgumentException("Assertion lifecycle cannot move backwards or replace a terminal decision");
        }
        next.set(index, assertion);
        return copy(displayName, headline, biography, visibility, roles, skills, experiences, next, entrepreneurSection, investorSection, advisorSection, now);
    }

    public ProfessionalProfile withEntrepreneurSection(EntrepreneurProfileSection section, Instant now) {
        ensureActive();
        Objects.requireNonNull(section, "section");
        if (section.equals(entrepreneurSection)) return this;
        return copy(displayName, headline, biography, visibility, roles, skills, experiences, assertions,
                section, investorSection, advisorSection, now);
    }

    public ProfessionalProfile withoutEntrepreneurSection(Instant now) {
        ensureActive();
        if (entrepreneurSection == null) return this;
        return copy(displayName, headline, biography, visibility, roles, skills, experiences, assertions,
                null, investorSection, advisorSection, now);
    }

    public ProfessionalProfile withInvestorSection(InvestorProfileSection section, Instant now) {
        ensureActive();
        Objects.requireNonNull(section, "section");
        if (section.equals(investorSection)) return this;
        return copy(displayName, headline, biography, visibility, roles, skills, experiences, assertions,
                entrepreneurSection, section, advisorSection, now);
    }

    public ProfessionalProfile withoutInvestorSection(Instant now) {
        ensureActive();
        if (investorSection == null) return this;
        return copy(displayName, headline, biography, visibility, roles, skills, experiences, assertions,
                entrepreneurSection, null, advisorSection, now);
    }

    public ProfessionalProfile withAdvisorSection(AdvisorProfileSection section, Instant now) {
        ensureActive();
        Objects.requireNonNull(section, "section");
        if (section.equals(advisorSection)) return this;
        return copy(displayName, headline, biography, visibility, roles, skills, experiences, assertions,
                entrepreneurSection, investorSection, section, now);
    }

    public ProfessionalProfile withoutAdvisorSection(Instant now) {
        ensureActive();
        if (advisorSection == null) return this;
        return copy(displayName, headline, biography, visibility, roles, skills, experiences, assertions,
                entrepreneurSection, investorSection, null, now);
    }

    public ProfessionalProfile archive(Instant now) {
        Objects.requireNonNull(now, "now");
        if (status == ProfileStatus.ARCHIVED) return this;
        validateMutationTime(now);
        return new ProfessionalProfile(id, canonicalSubjectReference, displayName, headline, biography,
                visibility, ProfileStatus.ARCHIVED, now, roles, skills, experiences, assertions, entrepreneurSection, investorSection, advisorSection,
                nextRevision(), createdAt, now);
    }

    public ProfessionalProfile restore(Instant now) {
        Objects.requireNonNull(now, "now");
        if (status == ProfileStatus.ACTIVE) return this;
        validateMutationTime(now);
        return new ProfessionalProfile(id, canonicalSubjectReference, displayName, headline, biography,
                visibility, ProfileStatus.ACTIVE, null, roles, skills, experiences, assertions, entrepreneurSection, investorSection, advisorSection,
                nextRevision(), createdAt, now);
    }

    private ProfessionalProfile copy(String nextDisplayName, String nextHeadline, String nextBiography,
            ProfileVisibility nextVisibility, List<ProfessionalRole> nextRoles,
            List<ProfessionalSkill> nextSkills, List<CareerExperience> nextExperiences,
            List<ProfessionalAssertion> nextAssertions, EntrepreneurProfileSection nextEntrepreneurSection,
            InvestorProfileSection nextInvestorSection, AdvisorProfileSection nextAdvisorSection, Instant now) {
        validateMutationTime(now);
        return new ProfessionalProfile(id, canonicalSubjectReference, nextDisplayName, nextHeadline,
                nextBiography, nextVisibility, status, archivedAt, nextRoles, nextSkills, nextExperiences, nextAssertions, nextEntrepreneurSection,
                nextInvestorSection, nextAdvisorSection, nextRevision(), createdAt, now);
    }

    private static <T> void requireUnique(List<T> values, String description) {
        Set<T> unique = new HashSet<>(values);
        if (unique.size() != values.size()) {
            throw new IllegalArgumentException("Duplicate " + description + " in profile aggregate");
        }
    }

    private long nextRevision() {
        return Math.incrementExact(revision);
    }

    private void ensureActive() {
        if (status != ProfileStatus.ACTIVE) {
            throw new IllegalStateException("Archived profiles must be restored before they can be changed");
        }
    }

    private void validateMutationTime(Instant now) {
        if (now.isBefore(updatedAt)) throw new IllegalArgumentException("Mutation time cannot precede updatedAt");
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

    public ProfessionalProfileId id() { return id; }
    public String canonicalSubjectReference() { return canonicalSubjectReference; }
    public String displayName() { return displayName; }
    public String headline() { return headline; }
    public String biography() { return biography; }
    public ProfileVisibility visibility() { return visibility; }
    public ProfileStatus status() { return status; }
    public Instant archivedAt() { return archivedAt; }
    public List<ProfessionalRole> roles() { return roles; }
    public List<ProfessionalSkill> skills() { return skills; }
    public List<CareerExperience> experiences() { return experiences; }
    public List<ProfessionalAssertion> assertions() { return assertions; }
    public EntrepreneurProfileSection entrepreneurSection() { return entrepreneurSection; }
    public InvestorProfileSection investorSection() { return investorSection; }
    public AdvisorProfileSection advisorSection() { return advisorSection; }
    public long revision() { return revision; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
}
