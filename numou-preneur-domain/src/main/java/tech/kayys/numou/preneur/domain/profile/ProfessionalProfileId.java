package tech.kayys.numou.preneur.domain.profile;

import java.util.Objects;
import java.util.UUID;

/** Stable profile identifier; not a canonical person or login identifier. */
public record ProfessionalProfileId(UUID value) {
    public ProfessionalProfileId {
        Objects.requireNonNull(value, "value");
    }
}
