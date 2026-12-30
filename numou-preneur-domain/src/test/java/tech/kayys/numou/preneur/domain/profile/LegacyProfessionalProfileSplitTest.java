package tech.kayys.numou.preneur.domain.profile;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LegacyProfessionalProfileSplitTest {
    private static final Instant CREATED = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant UPDATED = CREATED.plusSeconds(20);

    @Test
    void splitsLegacySnapshotWithoutLosingOwnedFieldsOrLifecycleMetadata() {
        ProfessionalProfile legacy = ProfessionalProfile.create(
                new ProfessionalProfileId(UUID.randomUUID()), "person:opaque-legacy", "Legacy Person", CREATED)
                .updatePresentation("Founder", "Tenant presentation", CREATED.plusSeconds(1))
                .changeVisibility(ProfileVisibility.ORGANIZATION, CREATED.plusSeconds(2))
                .addRole(new ProfessionalRole("FOUNDER", "Founder"), CREATED.plusSeconds(3))
                .addSkill(new ProfessionalSkill("JAVA", "Java", ProfessionalSkill.Proficiency.EXPERT), CREATED.plusSeconds(4))
                .addExperience(new CareerExperience("Example Ltd", "Founder",
                        LocalDate.of(2020, 1, 1), null, true), CREATED.plusSeconds(5))
                .withEntrepreneurSection(new EntrepreneurProfileSection(
                        "Builder", List.of("SaaS"), List.of("venture:opaque")), CREATED.plusSeconds(6))
                .withInvestorSection(new InvestorProfileSection(
                        "Patient capital", List.of("Climate"), List.of("Seed")), CREATED.plusSeconds(7))
                .withAdvisorSection(new AdvisorProfileSection(
                        "Operator", List.of("Product"), List.of("Mentoring")), CREATED.plusSeconds(8))
                .archive(UPDATED);

        ProfessionalClaimsId claimsId = new ProfessionalClaimsId(UUID.randomUUID());
        ProfessionalPresentationId presentationId = new ProfessionalPresentationId(UUID.randomUUID());
        LegacyProfessionalProfileSplit split =
                LegacyProfessionalProfileSplit.from(legacy, claimsId, presentationId);

        ProfessionalClaims claims = split.claims();
        ProfessionalPresentation presentation = split.presentation();

        assertEquals(claimsId, claims.id());
        assertEquals(presentationId, presentation.id());
        assertEquals(legacy.canonicalSubjectReference(), claims.canonicalSubjectReference());
        assertEquals(legacy.canonicalSubjectReference(), presentation.canonicalSubjectReference());

        assertEquals(legacy.skills(), claims.skills());
        assertEquals(legacy.experiences(), claims.experiences());
        assertEquals(legacy.assertions(), claims.assertions());
        assertTrue(claims.archived());
        assertEquals(legacy.archivedAt(), claims.archivedAt());

        assertEquals(legacy.displayName(), presentation.displayName());
        assertEquals(legacy.headline(), presentation.headline());
        assertEquals(legacy.biography(), presentation.biography());
        assertEquals(legacy.visibility(), presentation.visibility());
        assertEquals(legacy.roles(), presentation.roles());
        assertEquals(legacy.entrepreneurSection(), presentation.entrepreneurSection());
        assertEquals(legacy.investorSection(), presentation.investorSection());
        assertEquals(legacy.advisorSection(), presentation.advisorSection());
        assertEquals(legacy.status(), presentation.status());
        assertEquals(legacy.archivedAt(), presentation.archivedAt());

        assertEquals(legacy.revision(), claims.revision());
        assertEquals(legacy.revision(), presentation.revision());
        assertEquals(legacy.createdAt(), claims.createdAt());
        assertEquals(legacy.createdAt(), presentation.createdAt());
        assertEquals(legacy.updatedAt(), claims.updatedAt());
        assertEquals(legacy.updatedAt(), presentation.updatedAt());
    }

    @Test
    void migrationRequiresExplicitDestinationIdentitiesAndKeepsAggregatesOnSameSubject() {
        ProfessionalProfile legacy = ProfessionalProfile.create(
                new ProfessionalProfileId(UUID.randomUUID()), "person:opaque-1", "Person", CREATED);

        assertThrows(NullPointerException.class,
                () -> LegacyProfessionalProfileSplit.from(legacy, null, new ProfessionalPresentationId(UUID.randomUUID())));
        assertThrows(NullPointerException.class,
                () -> LegacyProfessionalProfileSplit.from(legacy, new ProfessionalClaimsId(UUID.randomUUID()), null));
        assertThrows(IllegalArgumentException.class, () -> new LegacyProfessionalProfileSplit(
                ProfessionalClaims.create(new ProfessionalClaimsId(UUID.randomUUID()), "person:a", CREATED),
                ProfessionalPresentation.create(new ProfessionalPresentationId(UUID.randomUUID()), "person:b", "Person", CREATED)));
    }

    @Test
    void repeatedMappingWithStableIdsProducesEquivalentSnapshots() {
        ProfessionalProfile legacy = ProfessionalProfile.create(
                new ProfessionalProfileId(UUID.randomUUID()), "person:opaque-repeat", "Person", CREATED)
                .addSkill(new ProfessionalSkill("RUST", "Rust", ProfessionalSkill.Proficiency.ADVANCED),
                        CREATED.plusSeconds(1));
        ProfessionalClaimsId claimsId = new ProfessionalClaimsId(UUID.randomUUID());
        ProfessionalPresentationId presentationId = new ProfessionalPresentationId(UUID.randomUUID());

        LegacyProfessionalProfileSplit first = LegacyProfessionalProfileSplit.from(legacy, claimsId, presentationId);
        LegacyProfessionalProfileSplit second = LegacyProfessionalProfileSplit.from(legacy, claimsId, presentationId);

        assertEquals(first.claims().id(), second.claims().id());
        assertEquals(first.claims().skills(), second.claims().skills());
        assertEquals(first.claims().revision(), second.claims().revision());
        assertEquals(first.presentation().id(), second.presentation().id());
        assertEquals(first.presentation().displayName(), second.presentation().displayName());
        assertEquals(first.presentation().revision(), second.presentation().revision());
    }
}
