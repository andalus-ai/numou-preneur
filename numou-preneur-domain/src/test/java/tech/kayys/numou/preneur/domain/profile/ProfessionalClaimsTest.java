package tech.kayys.numou.preneur.domain.profile;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProfessionalClaimsTest {
    private final Instant created = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void ownsGlobalClaimsAndEnforcesRevisionAndNoOpInvariants() {
        ProfessionalClaims claims = ProfessionalClaims.create(
                new ProfessionalClaimsId(UUID.randomUUID()), "person:opaque-1", created);
        ProfessionalSkill skill = new ProfessionalSkill("JAVA", "Java", ProfessionalSkill.Proficiency.ADVANCED);

        ProfessionalClaims changed = claims.addSkill(skill, created.plusSeconds(1));
        assertEquals(1, changed.revision());
        assertEquals(created, changed.createdAt());
        assertEquals(created.plusSeconds(1), changed.updatedAt());
        assertSame(changed, changed.addSkill(skill, created.minusSeconds(10)));
        assertEquals(1, changed.revision());

        ProfessionalClaims withExperience = changed.addExperience(new CareerExperience(
                "Example Ltd", "Engineer", LocalDate.of(2020, 1, 1), LocalDate.of(2022, 1, 1), false),
                created.plusSeconds(2));
        assertEquals(1, withExperience.skills().size());
        assertEquals(1, withExperience.experiences().size());
        assertThrows(UnsupportedOperationException.class, () -> withExperience.skills().clear());
    }

    @Test
    void comparesClaimStateForMigrationWithoutConfusingAggregateMetadata() {
        ProfessionalClaims first = ProfessionalClaims.create(
                new ProfessionalClaimsId(UUID.randomUUID()), "person:shared", created)
                .addSkill(new ProfessionalSkill("JAVA", "Java", ProfessionalSkill.Proficiency.ADVANCED),
                        created.plusSeconds(1));
        ProfessionalClaims second = ProfessionalClaims.create(
                new ProfessionalClaimsId(UUID.randomUUID()), "person:shared", created.plusSeconds(10))
                .addSkill(new ProfessionalSkill("JAVA", "Java", ProfessionalSkill.Proficiency.ADVANCED),
                        created.plusSeconds(11));

        assertTrue(first.hasSameClaimStateAs(second));
        assertTrue(second.hasSameClaimStateAs(first));
        assertFalse(first.hasSameClaimStateAs(null));

        ProfessionalClaims differentSubject = ProfessionalClaims.create(
                new ProfessionalClaimsId(UUID.randomUUID()), "person:other", created);
        assertFalse(first.hasSameClaimStateAs(differentSubject));

        ProfessionalClaims differentClaims = ProfessionalClaims.create(
                new ProfessionalClaimsId(UUID.randomUUID()), "person:shared", created)
                .addSkill(new ProfessionalSkill("KOTLIN", "Kotlin", ProfessionalSkill.Proficiency.ADVANCED),
                        created.plusSeconds(1));
        assertFalse(first.hasSameClaimStateAs(differentClaims));

        CareerExperience experience = new CareerExperience("Example Ltd", "Engineer",
                LocalDate.of(2020, 1, 1), LocalDate.of(2022, 1, 1), false);
        ProfessionalClaims withExperience = first.addExperience(experience, created.plusSeconds(2));
        assertFalse(first.hasSameClaimStateAs(withExperience));

        ProfessionalAssertion assertion = ProfessionalAssertion.declare(
                new ProfessionalAssertionId(UUID.randomUUID()),
                ProfessionalAssertionKind.ENTREPRENEUR_EXPERIENCE,
                "Founded a company", AssertionProvenance.SELF_DECLARED, null, created);
        ProfessionalClaims withAssertion = first.addAssertion(assertion, created.plusSeconds(2));
        assertFalse(first.hasSameClaimStateAs(withAssertion));
        ProfessionalClaims sameAssertion = ProfessionalClaims.create(
                new ProfessionalClaimsId(UUID.randomUUID()), "person:shared", created)
                .addSkill(new ProfessionalSkill("JAVA", "Java", ProfessionalSkill.Proficiency.ADVANCED),
                        created.plusSeconds(1))
                .addAssertion(assertion, created.plusSeconds(2));
        assertTrue(withAssertion.hasSameClaimStateAs(sameAssertion));

        assertFalse(first.hasSameClaimStateAs(first.archive(created.plusSeconds(2))));
        assertFalse(first.hasSameClaimStateAs(first.archive(created.plusSeconds(3))));
    }

    @Test
    void rejectsConflictingSkillCodeAndEditsAfterArchive() {
        ProfessionalClaims claims = ProfessionalClaims.create(
                new ProfessionalClaimsId(UUID.randomUUID()), "person:opaque-2", created);
        claims = claims.addSkill(new ProfessionalSkill("JAVA", "Java", ProfessionalSkill.Proficiency.ADVANCED),
                created.plusSeconds(1));
        ProfessionalClaims active = claims;
        assertThrows(IllegalArgumentException.class, () -> active.addSkill(
                new ProfessionalSkill("java", "Different label", ProfessionalSkill.Proficiency.EXPERT),
                created.plusSeconds(2)));
        ProfessionalClaims archived = claims.archive(created.plusSeconds(2));
        assertTrue(archived.archived());
        assertThrows(IllegalStateException.class, () -> archived.addSkill(
                new ProfessionalSkill("KOTLIN", "Kotlin", ProfessionalSkill.Proficiency.INTERMEDIATE),
                created.plusSeconds(3)));
        assertFalse(archived.restore(created.plusSeconds(3)).archived());
    }
}
