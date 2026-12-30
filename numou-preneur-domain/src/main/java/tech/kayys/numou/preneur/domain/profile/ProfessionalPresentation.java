package tech.kayys.numou.preneur.domain.profile;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/**
 * Tenant-local presentation for a canonical subject. The trusted tenant key is
 * deliberately supplied and enforced by the application/repository boundary,
 * not represented by a caller-controlled string in this domain aggregate.
 *
 * Claims and evidence are not copied here. Visibility is a presentation
 * preference only and never grants access or cross-tenant discovery.
 */
public final class ProfessionalPresentation {
    private final ProfessionalPresentationId id;
    private final String canonicalSubjectReference;
    private final String displayName;
    private final String headline;
    private final String biography;
    private final ProfileVisibility visibility;
    private final ProfileStatus status;
    private final Instant archivedAt;
    private final List<ProfessionalRole> roles;
    private final EntrepreneurProfileSection entrepreneurSection;
    private final InvestorProfileSection investorSection;
    private final AdvisorProfileSection advisorSection;
    private final long revision;
    private final Instant createdAt;
    private final Instant updatedAt;

    private ProfessionalPresentation(ProfessionalPresentationId id, String subjectReference,
            String displayName, String headline, String biography, ProfileVisibility visibility,
            ProfileStatus status, Instant archivedAt, List<ProfessionalRole> roles,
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
            throw new IllegalArgumentException("archivedAt must be present exactly when presentation is archived");
        }
        this.roles = List.copyOf(roles);
        if (new HashSet<>(this.roles.stream().map(ProfessionalRole::code).toList()).size() != this.roles.size()) {
            throw new IllegalArgumentException("Duplicate role code");
        }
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

    public static ProfessionalPresentation create(ProfessionalPresentationId id,
            String subjectReference, String displayName, Instant now) {
        Objects.requireNonNull(now, "now");
        return new ProfessionalPresentation(id, subjectReference, displayName, null, null,
                ProfileVisibility.PRIVATE, ProfileStatus.ACTIVE, null, List.of(),
                null, null, null, 0, now, now);
    }

    static ProfessionalPresentation restoreSnapshot(ProfessionalPresentationId id,
            String subjectReference, String displayName, String headline, String biography,
            ProfileVisibility visibility, ProfileStatus status, Instant archivedAt,
            List<ProfessionalRole> roles, EntrepreneurProfileSection entrepreneurSection,
            InvestorProfileSection investorSection, AdvisorProfileSection advisorSection,
            long revision, Instant createdAt, Instant updatedAt) {
        return new ProfessionalPresentation(id, subjectReference, displayName, headline, biography,
                visibility, status, archivedAt, roles, entrepreneurSection, investorSection,
                advisorSection, revision, createdAt, updatedAt);
    }

    public ProfessionalPresentation updatePresentation(String displayName, String headline,
            String biography, Instant now) {
        ensureActive();
        String nextName = required(displayName, "displayName", 160);
        String nextHeadline = optional(headline, 220);
        String nextBiography = optional(biography, 4_000);
        if (this.displayName.equals(nextName) && Objects.equals(this.headline, nextHeadline)
                && Objects.equals(this.biography, nextBiography)) return this;
        return copy(nextName, nextHeadline, nextBiography, visibility, roles,
                entrepreneurSection, investorSection, advisorSection, status, archivedAt, now);
    }

    public ProfessionalPresentation changeVisibility(ProfileVisibility next, Instant now) {
        ensureActive();
        Objects.requireNonNull(next, "next");
        if (visibility == next) return this;
        return copy(displayName, headline, biography, next, roles,
                entrepreneurSection, investorSection, advisorSection, status, archivedAt, now);
    }

    public ProfessionalPresentation addRole(ProfessionalRole role, Instant now) {
        ensureActive();
        Objects.requireNonNull(role, "role");
        ProfessionalRole existing = roles.stream().filter(x -> x.code().equals(role.code())).findFirst().orElse(null);
        if (existing != null) {
            if (existing.equals(role)) return this;
            throw new IllegalArgumentException("A role with this code already exists");
        }
        List<ProfessionalRole> next = new ArrayList<>(roles);
        next.add(role);
        return copy(displayName, headline, biography, visibility, next,
                entrepreneurSection, investorSection, advisorSection, status, archivedAt, now);
    }

    public ProfessionalPresentation withEntrepreneurSection(EntrepreneurProfileSection section, Instant now) {
        ensureActive();
        Objects.requireNonNull(section, "section");
        if (section.equals(entrepreneurSection)) return this;
        return copy(displayName, headline, biography, visibility, roles, section,
                investorSection, advisorSection, status, archivedAt, now);
    }

    public ProfessionalPresentation withInvestorSection(InvestorProfileSection section, Instant now) {
        ensureActive();
        Objects.requireNonNull(section, "section");
        if (section.equals(investorSection)) return this;
        return copy(displayName, headline, biography, visibility, roles, entrepreneurSection,
                section, advisorSection, status, archivedAt, now);
    }

    public ProfessionalPresentation withAdvisorSection(AdvisorProfileSection section, Instant now) {
        ensureActive();
        Objects.requireNonNull(section, "section");
        if (section.equals(advisorSection)) return this;
        return copy(displayName, headline, biography, visibility, roles, entrepreneurSection,
                investorSection, section, status, archivedAt, now);
    }

    public ProfessionalPresentation withoutEntrepreneurSection(Instant now) {
        ensureActive();
        if (entrepreneurSection == null) return this;
        return copy(displayName, headline, biography, visibility, roles, null,
                investorSection, advisorSection, status, archivedAt, now);
    }

    public ProfessionalPresentation withoutInvestorSection(Instant now) {
        ensureActive();
        if (investorSection == null) return this;
        return copy(displayName, headline, biography, visibility, roles, entrepreneurSection,
                null, advisorSection, status, archivedAt, now);
    }

    public ProfessionalPresentation withoutAdvisorSection(Instant now) {
        ensureActive();
        if (advisorSection == null) return this;
        return copy(displayName, headline, biography, visibility, roles, entrepreneurSection,
                investorSection, null, status, archivedAt, now);
    }

    public ProfessionalPresentation archive(Instant now) {
        Objects.requireNonNull(now, "now");
        if (status == ProfileStatus.ARCHIVED) return this;
        validateMutationTime(now);
        return copy(displayName, headline, biography, visibility, roles, entrepreneurSection,
                investorSection, advisorSection, ProfileStatus.ARCHIVED, now, now);
    }

    public ProfessionalPresentation restore(Instant now) {
        Objects.requireNonNull(now, "now");
        if (status == ProfileStatus.ACTIVE) return this;
        validateMutationTime(now);
        return copy(displayName, headline, biography, visibility, roles, entrepreneurSection,
                investorSection, advisorSection, ProfileStatus.ACTIVE, null, now);
    }

    private ProfessionalPresentation copy(String nextName, String nextHeadline, String nextBiography,
            ProfileVisibility nextVisibility, List<ProfessionalRole> nextRoles,
            EntrepreneurProfileSection nextEntrepreneur, InvestorProfileSection nextInvestor,
            AdvisorProfileSection nextAdvisor, ProfileStatus nextStatus, Instant nextArchivedAt, Instant now) {
        validateMutationTime(now);
        return new ProfessionalPresentation(id, canonicalSubjectReference, nextName, nextHeadline,
                nextBiography, nextVisibility, nextStatus, nextArchivedAt, nextRoles,
                nextEntrepreneur, nextInvestor, nextAdvisor, Math.incrementExact(revision), createdAt, now);
    }

    private void ensureActive() {
        if (status != ProfileStatus.ACTIVE) throw new IllegalStateException("Archived presentation cannot be edited");
    }

    private void validateMutationTime(Instant now) {
        Objects.requireNonNull(now, "now");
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

    public ProfessionalPresentationId id() { return id; }
    public String canonicalSubjectReference() { return canonicalSubjectReference; }
    public String displayName() { return displayName; }
    public String headline() { return headline; }
    public String biography() { return biography; }
    public ProfileVisibility visibility() { return visibility; }
    public ProfileStatus status() { return status; }
    public Instant archivedAt() { return archivedAt; }
    public List<ProfessionalRole> roles() { return roles; }
    public EntrepreneurProfileSection entrepreneurSection() { return entrepreneurSection; }
    public InvestorProfileSection investorSection() { return investorSection; }
    public AdvisorProfileSection advisorSection() { return advisorSection; }
    public long revision() { return revision; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
}
