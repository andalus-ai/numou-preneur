package tech.kayys.numou.preneur.domain.profile;

import java.util.Objects;
import java.util.UUID;

/** Identity of a subject-global professional claims aggregate; not an Identity subject ID. */
public record ProfessionalClaimsId(UUID value) {
    public ProfessionalClaimsId { Objects.requireNonNull(value, "value"); }
}
