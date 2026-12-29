package tech.kayys.numou.preneur.domain.profile;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
    private final List<ProfessionalRole> roles;
    private final List<ProfessionalSkill> skills;
    private final List<CareerExperience> experiences;
    private final long revision;
    private final Instant createdAt;
    private final Instant updatedAt;

    private ProfessionalProfile(ProfessionalProfileId id, String subjectReference, String displayName,
            String headline, String biography, ProfileVisibility visibility, List<ProfessionalRole> roles,
            List<ProfessionalSkill> skills, List<CareerExperience> experiences, long revision,
            Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.canonicalSubjectReference = required(subjectReference, "canonicalSubjectReference", 200);
        this.displayName = required(displayName, "displayName", 160);
        this.headline = optional(headline, 220);
        this.biography = optional(biography, 4_000);
        this.visibility = Objects.requireNonNull(visibility, "visibility");
        this.roles = List.copyOf(roles);
        this.skills = List.copyOf(skills);
        this.experiences = List.copyOf(experiences);
        if (revision < 0) throw new IllegalArgumentException("revision cannot be negative");
        this.revision = revision;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt cannot precede createdAt");
    }

    public static ProfessionalProfile create(ProfessionalProfileId id, String subjectReference,
            String displayName, Instant now) {
        return new ProfessionalProfile(id, subjectReference, displayName, null, null,
                ProfileVisibility.PRIVATE, List.of(), List.of(), List.of(), 0, now, now);
    }

    public ProfessionalProfile updatePresentation(String headline, String biography, Instant now) {
        String nextHeadline = optional(headline, 220);
        String nextBiography = optional(biography, 4_000);
        if (Objects.equals(this.headline, nextHeadline) && Objects.equals(this.biography, nextBiography)) return this;
        return copy(nextHeadline, nextBiography, visibility, roles, skills, experiences, now);
    }

    public ProfessionalProfile changeVisibility(ProfileVisibility next, Instant now) {
        Objects.requireNonNull(next, "next");
        if (visibility == next) return this;
        return copy(headline, biography, next, roles, skills, experiences, now);
    }

    public ProfessionalProfile addRole(ProfessionalRole role, Instant now) {
        Objects.requireNonNull(role, "role");
        if (roles.contains(role)) return this;
        List<ProfessionalRole> next = new ArrayList<>(roles);
        next.add(role);
        return copy(headline, biography, visibility, next, skills, experiences, now);
    }

    public ProfessionalProfile addSkill(ProfessionalSkill skill, Instant now) {
        Objects.requireNonNull(skill, "skill");
        if (skills.stream().anyMatch(existing -> existing.code().equals(skill.code()))) {
            throw new IllegalArgumentException("A skill with this code already exists");
        }
        List<ProfessionalSkill> next = new ArrayList<>(skills);
        next.add(skill);
        return copy(headline, biography, visibility, roles, next, experiences, now);
    }

    public ProfessionalProfile addExperience(CareerExperience experience, Instant now) {
        Objects.requireNonNull(experience, "experience");
        if (experiences.contains(experience)) return this;
        List<CareerExperience> next = new ArrayList<>(experiences);
        next.add(experience);
        return copy(headline, biography, visibility, roles, skills, next, now);
    }

    private ProfessionalProfile copy(String nextHeadline, String nextBiography, ProfileVisibility nextVisibility,
            List<ProfessionalRole> nextRoles, List<ProfessionalSkill> nextSkills,
            List<CareerExperience> nextExperiences, Instant now) {
        Objects.requireNonNull(now, "now");
        if (now.isBefore(updatedAt)) throw new IllegalArgumentException("Mutation time cannot precede updatedAt");
        return new ProfessionalProfile(id, canonicalSubjectReference, displayName, nextHeadline,
                nextBiography, nextVisibility, nextRoles, nextSkills, nextExperiences,
                revision + 1, createdAt, now);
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
    public List<ProfessionalRole> roles() { return roles; }
    public List<ProfessionalSkill> skills() { return skills; }
    public List<CareerExperience> experiences() { return experiences; }
    public long revision() { return revision; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
}
