package tech.kayys.numou.preneur.domain.profile;

import java.util.List;

/**
 * Optional descriptive entrepreneur presentation. Venture lifecycle, ownership,
 * legal authority and operating status remain owned by their respective capabilities.
 */
public record EntrepreneurProfileSection(String summary, List<String> focusAreas, List<String> ventureReferences) {
    public EntrepreneurProfileSection {
        summary = ProfileSectionSupport.required(summary, "summary", 2_000);
        focusAreas = ProfileSectionSupport.values(focusAreas, "focusAreas", 12, 80);
        ventureReferences = ProfileSectionSupport.values(ventureReferences, "ventureReferences", 30, 200);
    }
}
