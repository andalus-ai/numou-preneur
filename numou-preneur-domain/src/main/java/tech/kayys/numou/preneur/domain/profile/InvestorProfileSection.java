package tech.kayys.numou.preneur.domain.profile;

import java.util.List;

/**
 * Optional descriptive investor-interest presentation. This section does not
 * represent an offer, commitment, proof of funds, suitability or regulated status.
 */
public record InvestorProfileSection(String thesis, List<String> sectorsOfInterest, List<String> stagesOfInterest) {
    public InvestorProfileSection {
        thesis = ProfileSectionSupport.required(thesis, "thesis", 2_000);
        sectorsOfInterest = ProfileSectionSupport.values(sectorsOfInterest, "sectorsOfInterest", 12, 80);
        stagesOfInterest = ProfileSectionSupport.values(stagesOfInterest, "stagesOfInterest", 12, 80);
    }
}
