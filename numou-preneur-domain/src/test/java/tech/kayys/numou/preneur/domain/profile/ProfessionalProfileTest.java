package tech.kayys.numou.preneur.domain.profile;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProfessionalProfileTest {
    private static final Instant NOW = Instant.parse("2026-12-29T00:00:00Z");
    private static final Instant LATER = NOW.plusSeconds(60);

    @Test
    void createsPrivateActiveProfileWithRevisionZero() {
        var profile = profile();
        assertEquals("Ada Lovelace", profile.displayName());
        assertEquals(ProfileVisibility.PRIVATE, profile.visibility());
        assertEquals(ProfileStatus.ACTIVE, profile.status());
        assertNull(profile.archivedAt());
        assertEquals(0, profile.revision());
    }

    @Test
    void supportsMultipleProfessionalRoles() {
        var profile = profile()
                .addRole(new ProfessionalRole("ENTREPRENEUR", "Entrepreneur"), NOW)
                .addRole(new ProfessionalRole("INVESTOR", "Investor"), NOW);
        assertEquals(2, profile.roles().size());
        assertEquals(2, profile.revision());
    }

    @Test
    void roleCodesAreUniqueAndExactDuplicatesAreNoOps() {
        var founder = new ProfessionalRole("FOUNDER", "Founder");
        var profile = profile().addRole(founder, NOW);

        assertSame(profile, profile.addRole(new ProfessionalRole("founder", "Founder"), LATER));
        assertThrows(IllegalArgumentException.class, () -> profile.addRole(
                new ProfessionalRole("FOUNDER", "Company founder"), LATER));
        assertEquals(1, profile.roles().size());
        assertEquals(1, profile.revision());
    }

    @Test
    void noOpMutationDoesNotAdvanceRevision() {
        var profile = profile();
        assertSame(profile, profile.changeVisibility(ProfileVisibility.PRIVATE, NOW));
        assertSame(profile, profile.updateDisplayName("Ada Lovelace", NOW));
        assertEquals(0, profile.revision());
    }

    @Test
    void updatesDisplayNameAndRevision() {
        var updated = profile().updateDisplayName("Ada Byron", LATER);
        assertEquals("Ada Byron", updated.displayName());
        assertEquals(1, updated.revision());
        assertEquals(LATER, updated.updatedAt());
    }

    @Test
    void archiveIsReversibleAndRetainsProfileData() {
        var original = profile().addRole(new ProfessionalRole("FOUNDER", "Founder"), NOW);
        var archived = original.archive(LATER);

        assertEquals(ProfileStatus.ARCHIVED, archived.status());
        assertEquals(LATER, archived.archivedAt());
        assertEquals(original.roles(), archived.roles());
        assertEquals(original.canonicalSubjectReference(), archived.canonicalSubjectReference());
        assertEquals(original.revision() + 1, archived.revision());
        assertThrows(IllegalStateException.class,
                () -> archived.updateDisplayName("Ada Byron", LATER));

        var restored = archived.restore(LATER.plusSeconds(60));
        assertEquals(ProfileStatus.ACTIVE, restored.status());
        assertNull(restored.archivedAt());
        assertEquals(original.roles(), restored.roles());
        assertEquals(archived.revision() + 1, restored.revision());
    }

    @Test
    void repeatedArchiveAndRestoreAreNoOps() {
        var profile = profile();
        assertSame(profile, profile.restore(NOW));
        var archived = profile.archive(LATER);
        assertSame(archived, archived.archive(LATER.plusSeconds(60)));
    }

    @Test
    void rejectsMutationTimeBeforeLastUpdate() {
        var updated = profile().updateDisplayName("Ada Byron", LATER);
        assertThrows(IllegalArgumentException.class,
                () -> updated.archive(NOW));
    }

    @Test
    void skillCodeMatchingIsNormalizedAndExactDuplicatesAreNoOps() {
        var strategy = new ProfessionalSkill(
                "STRATEGY", "Strategy", ProfessionalSkill.Proficiency.ADVANCED);
        var profile = profile().addSkill(strategy, NOW);

        assertSame(profile, profile.addSkill(new ProfessionalSkill(
                "strategy", "Strategy", ProfessionalSkill.Proficiency.ADVANCED), LATER));
        assertEquals(1, profile.skills().size());
        assertEquals(1, profile.revision());
        assertEquals(NOW, profile.updatedAt());
    }

    @Test
    void conflictingSkillAttributesCannotReuseAnExistingCode() {
        var profile = profile().addSkill(
                new ProfessionalSkill("STRATEGY", "Strategy", ProfessionalSkill.Proficiency.ADVANCED), NOW);

        assertThrows(IllegalArgumentException.class, () -> profile.addSkill(
                new ProfessionalSkill("strategy", "Business strategy", ProfessionalSkill.Proficiency.ADVANCED), LATER));
        assertThrows(IllegalArgumentException.class, () -> profile.addSkill(
                new ProfessionalSkill("strategy", "Strategy", ProfessionalSkill.Proficiency.EXPERT), LATER));
        assertEquals(1, profile.skills().size());
        assertEquals(1, profile.revision());
        assertEquals(NOW, profile.updatedAt());
    }

    @Test
    void careerHistoryAllowsDistinctPeriodsAtTheSameOrganizationAndPosition() {
        var firstPeriod = new CareerExperience("Example Co", "Founder",
                LocalDate.of(2020, 1, 1), LocalDate.of(2022, 12, 31), false);
        var secondPeriod = new CareerExperience("Example Co", "Founder",
                LocalDate.of(2024, 1, 1), null, true);

        var profile = profile().addExperience(firstPeriod, NOW);
        var withSecondPeriod = profile.addExperience(secondPeriod, LATER);

        assertEquals(List.of(firstPeriod, secondPeriod), withSecondPeriod.experiences());
        assertEquals(2, withSecondPeriod.revision());
        assertSame(withSecondPeriod, withSecondPeriod.addExperience(
                new CareerExperience("Example Co", "Founder",
                        LocalDate.of(2024, 1, 1), null, true), LATER.plusSeconds(1)));
        assertEquals(2, withSecondPeriod.experiences().size());
        assertEquals(2, withSecondPeriod.revision());
    }

    @Test
    void aggregateCollectionAccessorsAreImmutableAndPreserveInsertionOrder() {
    void exactCareerExperienceDuplicatesAreNoOps() {
        var experience = new CareerExperience(
                "Example Co", "Founder", LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1), false);
        var profile = profile().addExperience(experience, NOW);

        assertSame(profile, profile.addExperience(experience, LATER));
        assertEquals(1, profile.experiences().size());
        assertEquals(1, profile.revision());
        assertEquals(NOW, profile.updatedAt());
    }

    @Test
    void careerHistoryAllowsDistinctPeriodsAtTheSameOrganizationAndPosition() {
        var firstPeriod = new CareerExperience(
                "Example Co", "Founder", LocalDate.of(2020, 1, 1), LocalDate.of(2021, 1, 1), false);
        var secondPeriod = new CareerExperience(
                "Example Co", "Founder", LocalDate.of(2023, 1, 1), LocalDate.of(2024, 1, 1), false);

        var profile = profile().addExperience(firstPeriod, NOW).addExperience(secondPeriod, LATER);

        assertEquals(2, profile.experiences().size());
        assertEquals(2, profile.revision());
        assertEquals(LATER, profile.updatedAt());
    }

    @Test
    void collectionAccessorsExposeImmutableSnapshots() {
        var profile = profile()
                .addRole(new ProfessionalRole("FOUNDER", "Founder"), NOW)
                .addSkill(new ProfessionalSkill("STRATEGY", "Strategy",
                        ProfessionalSkill.Proficiency.ADVANCED), NOW)
                .addExperience(new CareerExperience("Example Co", "Founder",
                        LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1), false), NOW);

        assertThrows(UnsupportedOperationException.class,
                () -> profile.roles().add(new ProfessionalRole("INVESTOR", "Investor")));
        assertThrows(UnsupportedOperationException.class,
                () -> profile.skills().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> profile.experiences().clear());
    }

    @Test
    void collectionOrderIsPreservedAcrossMutationsArchiveAndRestore() {
        var firstRole = new ProfessionalRole("FOUNDER", "Founder");
        var secondRole = new ProfessionalRole("INVESTOR", "Investor");
        var firstSkill = new ProfessionalSkill("STRATEGY", "Strategy",
                ProfessionalSkill.Proficiency.ADVANCED);
        var secondSkill = new ProfessionalSkill("FINANCE", "Finance",
                ProfessionalSkill.Proficiency.INTERMEDIATE);
        var firstExperience = new CareerExperience("First Co", "Founder",
                LocalDate.of(2020, 1, 1), LocalDate.of(2021, 1, 1), false);
        var secondExperience = new CareerExperience("Second Co", "Advisor",
                LocalDate.of(2022, 1, 1), null, true);

        var profile = profile()
                .addRole(firstRole, NOW).addRole(secondRole, NOW)
                .addSkill(firstSkill, NOW).addSkill(secondSkill, NOW)
                .addExperience(firstExperience, NOW).addExperience(secondExperience, NOW);

        assertEquals(List.of(firstRole, secondRole), profile.roles());
        assertEquals(List.of(firstSkill, secondSkill), profile.skills());
        assertEquals(List.of(firstExperience, secondExperience), profile.experiences());
        assertThrows(UnsupportedOperationException.class, () -> profile.roles().add(
                new ProfessionalRole("ADVISOR", "Advisor")));
        assertThrows(UnsupportedOperationException.class, () -> profile.skills().clear());
        assertThrows(UnsupportedOperationException.class, () -> profile.experiences().remove(0));
    }

    @Test
    void validatesCareerDateRange() {
        assertThrows(IllegalArgumentException.class, () -> new CareerExperience(
                "Example Co", "Founder", LocalDate.of(2024, 1, 1), LocalDate.of(2023, 1, 1), false));
    }

    private ProfessionalProfile profile() {
        return ProfessionalProfile.create(new ProfessionalProfileId(UUID.randomUUID()),
                "identity:person:synthetic", " Ada Lovelace ", NOW);
    }
}
