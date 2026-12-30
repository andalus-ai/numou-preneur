package tech.kayys.numou.preneur.domain.profile;

import java.util.Objects;

/**
 * Explicit, lossless in-memory split of a legacy profile snapshot.
 *
 * The caller supplies both destination aggregate identifiers. In particular,
 * the presentation identifier must be allocated by a migration boundary that
 * has resolved the trusted tenant owner; this mapper has no tenant input and
 * cannot infer or authorize tenant ownership.
 *
 * Re-running with the same source snapshot and destination identifiers yields
 * equivalent aggregate snapshots. Durable idempotency and source-to-target ID
 * mapping belong to the migration ledger/adapter, not this value object.
 */
public record LegacyProfessionalProfileSplit(
        ProfessionalClaims claims,
        ProfessionalPresentation presentation) {

    public LegacyProfessionalProfileSplit {
        Objects.requireNonNull(claims, "claims");
        Objects.requireNonNull(presentation, "presentation");
        if (!claims.canonicalSubjectReference().equals(presentation.canonicalSubjectReference())) {
            throw new IllegalArgumentException("Split aggregates must reference the same canonical subject");
        }
    }

    public static LegacyProfessionalProfileSplit from(
            ProfessionalProfile legacy,
            ProfessionalClaimsId claimsId,
            ProfessionalPresentationId presentationId) {
        Objects.requireNonNull(legacy, "legacy");
        Objects.requireNonNull(claimsId, "claimsId");
        Objects.requireNonNull(presentationId, "presentationId");

        return new LegacyProfessionalProfileSplit(
                ProfessionalClaims.restoreSnapshot(
                        claimsId,
                        legacy.canonicalSubjectReference(),
                        legacy.skills(),
                        legacy.experiences(),
                        legacy.assertions(),
                        legacy.revision(),
                        legacy.createdAt(),
                        legacy.updatedAt(),
                        legacy.status() == ProfileStatus.ARCHIVED),
                ProfessionalPresentation.restoreSnapshot(
                        presentationId,
                        legacy.canonicalSubjectReference(),
                        legacy.displayName(),
                        legacy.headline(),
                        legacy.biography(),
                        legacy.visibility(),
                        legacy.status(),
                        legacy.archivedAt(),
                        legacy.roles(),
                        legacy.entrepreneurSection(),
                        legacy.investorSection(),
                        legacy.advisorSection(),
                        legacy.revision(),
                        legacy.createdAt(),
                        legacy.updatedAt()));
    }
}
