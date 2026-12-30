package tech.kayys.numou.preneur.domain.profile;

import java.util.Objects;
import java.util.UUID;

/** Identity of one tenant-local presentation; tenant ownership is enforced by the application boundary. */
public record ProfessionalPresentationId(UUID value) {
    public ProfessionalPresentationId { Objects.requireNonNull(value, "value"); }
}
