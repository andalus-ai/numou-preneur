package tech.kayys.numou.preneur.domain.profile;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProfessionalPresentationTest {
    private final Instant created = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void ownsOnlyTenantLocalPresentationAndComposableSections() {
        ProfessionalPresentation presentation = ProfessionalPresentation.create(
                new ProfessionalPresentationId(UUID.randomUUID()), "person:opaque-1", "A Person", created);
        ProfessionalPresentation changed = presentation
                .updatePresentation("A Person", "Founder", "Local tenant biography", created.plusSeconds(1))
                .changeVisibility(ProfileVisibility.ORGANIZATION, created.plusSeconds(2))
                .addRole(new ProfessionalRole("FOUNDER", "Founder"), created.plusSeconds(3))
                .withEntrepreneurSection(new EntrepreneurProfileSection("Builder", List.of("SaaS"), List.of("venture:opaque")),
                        created.plusSeconds(4));

        assertEquals("Founder", changed.headline());
        assertEquals(ProfileVisibility.ORGANIZATION, changed.visibility());
        assertEquals(1, changed.roles().size());
        assertNotNull(changed.entrepreneurSection());
        assertNull(changed.investorSection());
        assertEquals(4, changed.revision());
        assertSame(changed, changed.withEntrepreneurSection(changed.entrepreneurSection(), created));
        assertThrows(UnsupportedOperationException.class, () -> changed.roles().clear());
    }

    @Test
    void optionalSectionsCanBeRemovedWithoutChangingUnrelatedSections() {
        ProfessionalPresentation presentation = ProfessionalPresentation.create(
                new ProfessionalPresentationId(UUID.randomUUID()), "person:opaque-2", "Person", created)
                .withEntrepreneurSection(new EntrepreneurProfileSection("Builder", List.of("SaaS"), List.of()),
                        created.plusSeconds(1))
                .withInvestorSection(new InvestorProfileSection("Long-term", List.of("Climate"), List.of("Seed")),
                        created.plusSeconds(2))
                .withAdvisorSection(new AdvisorProfileSection("Operator", List.of("Strategy"), List.of("Mentoring")),
                        created.plusSeconds(3));

        ProfessionalPresentation withoutEntrepreneur = presentation.withoutEntrepreneurSection(created.plusSeconds(4));
        assertNull(withoutEntrepreneur.entrepreneurSection());
        assertNotNull(withoutEntrepreneur.investorSection());
        assertNotNull(withoutEntrepreneur.advisorSection());
        assertEquals(4, withoutEntrepreneur.revision());
        assertEquals(created.plusSeconds(4), withoutEntrepreneur.updatedAt());

        ProfessionalPresentation withoutInvestor = withoutEntrepreneur.withoutInvestorSection(created.plusSeconds(5));
        assertNull(withoutInvestor.investorSection());
        assertNotNull(withoutInvestor.advisorSection());
        assertEquals(5, withoutInvestor.revision());

        ProfessionalPresentation withoutAdvisor = withoutInvestor.withoutAdvisorSection(created.plusSeconds(6));
        assertNull(withoutAdvisor.advisorSection());
        assertEquals(6, withoutAdvisor.revision());

        assertSame(withoutAdvisor, withoutAdvisor.withoutEntrepreneurSection(created.minusSeconds(1)));
        assertSame(withoutAdvisor, withoutAdvisor.withoutInvestorSection(created.minusSeconds(1)));
        assertSame(withoutAdvisor, withoutAdvisor.withoutAdvisorSection(created.minusSeconds(1)));
        assertEquals(6, withoutAdvisor.revision());
        assertEquals(created.plusSeconds(6), withoutAdvisor.updatedAt());
    }

    @Test
    void archivedPresentationCannotRemoveOptionalSections() {
        ProfessionalPresentation presentation = ProfessionalPresentation.create(
                new ProfessionalPresentationId(UUID.randomUUID()), "person:opaque-3", "Person", created)
                .withEntrepreneurSection(new EntrepreneurProfileSection("Builder", List.of(), List.of()),
                        created.plusSeconds(1));
        ProfessionalPresentation archived = presentation.archive(created.plusSeconds(2));

        assertThrows(IllegalStateException.class,
                () -> archived.withoutEntrepreneurSection(created.plusSeconds(3)));
        assertThrows(IllegalStateException.class,
                () -> archived.withoutInvestorSection(created.plusSeconds(3)));
        assertThrows(IllegalStateException.class,
                () -> archived.withoutAdvisorSection(created.plusSeconds(3)));
    }

    @Test
    void visibilityIsNotAnAuthorizationGrantAndArchiveIsReversible() {
        ProfessionalPresentation presentation = ProfessionalPresentation.create(
                new ProfessionalPresentationId(UUID.randomUUID()), "organization:opaque-1", "Org", created)
                .changeVisibility(ProfileVisibility.PUBLIC, created.plusSeconds(1));
        assertEquals(ProfileVisibility.PUBLIC, presentation.visibility());
        ProfessionalPresentation archived = presentation.archive(created.plusSeconds(2));
        assertEquals(ProfileStatus.ARCHIVED, archived.status());
        assertThrows(IllegalStateException.class, () -> archived.changeVisibility(
                ProfileVisibility.PRIVATE, created.plusSeconds(3)));
        assertEquals(ProfileStatus.ACTIVE, archived.restore(created.plusSeconds(3)).status());
    }
}
