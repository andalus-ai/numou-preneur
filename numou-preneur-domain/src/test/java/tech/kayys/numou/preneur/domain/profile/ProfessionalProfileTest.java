package tech.kayys.numou.preneur.domain.profile;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProfessionalProfileTest {
    private static final Instant NOW = Instant.parse("2026-12-29T00:00:00Z");

    @Test
    void createsPrivateProfileWithRevisionZero() {
        var profile = profile();
        assertEquals("Ada Lovelace", profile.displayName());
        assertEquals(ProfileVisibility.PRIVATE, profile.visibility());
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
    void noOpMutationDoesNotAdvanceRevision() {
        var profile = profile();
        assertSame(profile, profile.changeVisibility(ProfileVisibility.PRIVATE, NOW));
        assertEquals(0, profile.revision());
    }

    @Test
    void rejectsDuplicateSkillCode() {
        var profile = profile().addSkill(
                new ProfessionalSkill("STRATEGY", "Strategy", ProfessionalSkill.Proficiency.ADVANCED), NOW);
        assertThrows(IllegalArgumentException.class, () -> profile.addSkill(
                new ProfessionalSkill("strategy", "Business strategy", ProfessionalSkill.Proficiency.EXPERT), NOW));
    }

    @Test
    void validatesCareerDateRange() {
        assertThrows(IllegalArgumentException.class, () -> new CareerExperience(
                "Example Co", "Founder", LocalDate.of(2024, 1, 1), LocalDate.of(2023, 1, 1), false));
    }

    private ProfessionalProfile profile() {
        return ProfessionalProfile.create(ProfessionalProfileId.of(UUID.randomUUID()),
                "identity:person:synthetic", " Ada Lovelace ", NOW);
    }
}
