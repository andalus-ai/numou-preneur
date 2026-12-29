package tech.kayys.numou.preneur.domain.profile;

import java.util.Objects;
import java.util.UUID;

/** Preneur-owned assertion identifier; not an identity or credential identifier. */
public record ProfessionalAssertionId(UUID value) {
    public ProfessionalAssertionId {
        Objects.requireNonNull(value, "value");
    }
}
