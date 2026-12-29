package tech.kayys.numou.preneur.domain.profile;

import java.time.LocalDate;
import java.util.Objects;

/** Career claim; provenance and verification state are not inferred. */
public record CareerExperience(
        String organizationName,
        String positionTitle,
        LocalDate startedOn,
        LocalDate endedOn,
        boolean current) {

    public CareerExperience {
        Objects.requireNonNull(organizationName, "organizationName");
        Objects.requireNonNull(positionTitle, "positionTitle");
        Objects.requireNonNull(startedOn, "startedOn");
        organizationName = organizationName.trim();
        positionTitle = positionTitle.trim();
        if (organizationName.isBlank() || organizationName.length() > 200) {
            throw new IllegalArgumentException("Organization name must contain 1-200 characters");
        }
        if (positionTitle.isBlank() || positionTitle.length() > 160) {
            throw new IllegalArgumentException("Position title must contain 1-160 characters");
        }
        if (current && endedOn != null) throw new IllegalArgumentException("Current experience cannot have an end date");
        if (!current && endedOn == null) throw new IllegalArgumentException("Past experience requires an end date");
        if (endedOn != null && endedOn.isBefore(startedOn)) {
            throw new IllegalArgumentException("End date cannot precede start date");
        }
    }
}
