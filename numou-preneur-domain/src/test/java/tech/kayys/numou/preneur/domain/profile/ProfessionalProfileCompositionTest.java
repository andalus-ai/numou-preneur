package tech.kayys.numou.preneur.domain.profile;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProfessionalProfileCompositionTest {
    private static final Instant NOW = Instant.parse("2026-12-29T00:00:00Z");
    private static final Instant LATER = NOW.plusSeconds(60);

    @Test
    void supportsAllProfessionalSectionsAtTheSameTime() {
        var profile = profile()
                .withEntrepreneurSection(new EntrepreneurProfileSection(
                        "Builds early-stage products", List.of("Product strategy"), List.of("venture:opaque-1")), NOW)
                .withInvestorSection(new InvestorProfileSection(
                        "Interested in durable businesses", List.of("Climate"), List.of("Seed")), LATER)
                .withAdvisorSection(new AdvisorProfileSection(
                        "Supports operating teams", List.of("Go-to-market"), List.of("Mentoring")), LATER.plusSeconds(60));

        assertNotNull(profile.entrepreneurSection());
        assertNotNull(profile.investorSection());
        assertNotNull(profile.advisorSection());
        assertEquals(3, profile.revision());
    }

    @Test
    void replacingAndRemovingSectionsAreRevisionedAndNoOpSafe() {
        var section = new EntrepreneurProfileSection("Founder experience", List.of("Operations"), List.of());
        var profile = profile().withEntrepreneurSection(section, NOW);

        assertSame(profile, profile.withEntrepreneurSection(section, LATER));
        var removed = profile.withoutEntrepreneurSection(LATER);
        assertNull(removed.entrepreneurSection());
        assertEquals(profile.revision() + 1, removed.revision());
        assertSame(removed, removed.withoutEntrepreneurSection(LATER.plusSeconds(60)));
    }

    @Test
    void sectionChangesDoNotEraseOtherSectionsOrAssertions() {
        var entrepreneur = new EntrepreneurProfileSection("Founder", List.of("Strategy"), List.of());
        var investor = new InvestorProfileSection("Long-term thesis", List.of("Health"), List.of("Growth"));
        var profile = profile().withEntrepreneurSection(entrepreneur, NOW).withInvestorSection(investor, LATER);

        var changed = profile.withoutEntrepreneurSection(LATER.plusSeconds(60));
        assertNull(changed.entrepreneurSection());
        assertEquals(investor, changed.investorSection());
    }

    @Test
    void archivedProfileRetainsSectionsAndCannotChangeThem() {
        var section = new AdvisorProfileSection("Advisory", List.of("Finance operations"), List.of("Mentoring"));
        var profile = profile().withAdvisorSection(section, NOW).archive(LATER);

        assertEquals(section, profile.advisorSection());
        assertThrows(IllegalStateException.class,
                () -> profile.withoutAdvisorSection(LATER.plusSeconds(60)));
    }

    @Test
    void sectionCollectionsAreDefensivelyCopiedAndRejectDuplicates() {
        var areas = new ArrayList<>(List.of("Strategy"));
        var section = new EntrepreneurProfileSection("Founder", areas, List.of());
        areas.add("Operations");

        assertEquals(List.of("Strategy"), section.focusAreas());
        assertThrows(IllegalArgumentException.class,
                () -> new InvestorProfileSection("Thesis", List.of("Climate", "Climate"), List.of()));
    }

    @Test
    void sectionTextAndCollectionBoundsAreValidated() {
        assertThrows(IllegalArgumentException.class,
                () -> new AdvisorProfileSection(" ", List.of(), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new EntrepreneurProfileSection("Founder", java.util.Collections.nCopies(13, "Area"), List.of()));
    }

    private ProfessionalProfile profile() {
        return ProfessionalProfile.create(new ProfessionalProfileId(UUID.randomUUID()),
                "identity:person:synthetic", "Ada Lovelace", NOW);
    }
}
