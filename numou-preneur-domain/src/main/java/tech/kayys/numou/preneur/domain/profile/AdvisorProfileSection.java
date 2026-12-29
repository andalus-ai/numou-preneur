package tech.kayys.numou.preneur.domain.profile;

import java.util.List;

/**
 * Optional descriptive advisor presentation. It does not establish a legal
 * appointment, employment relationship, professional license or engagement.
 */
public record AdvisorProfileSection(String summary, List<String> expertiseAreas, List<String> engagementFormats) {
    public AdvisorProfileSection {
        summary = ProfileSectionSupport.required(summary, "summary", 2_000);
        expertiseAreas = ProfileSectionSupport.values(expertiseAreas, "expertiseAreas", 12, 80);
        engagementFormats = ProfileSectionSupport.values(engagementFormats, "engagementFormats", 8, 80);
    }
}
