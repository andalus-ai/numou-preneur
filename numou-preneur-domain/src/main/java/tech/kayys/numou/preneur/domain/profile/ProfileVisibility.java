package tech.kayys.numou.preneur.domain.profile;

/** Presentation preference only; it never replaces authorization checks. */
public enum ProfileVisibility {
    PRIVATE,
    CONNECTIONS,
    ORGANIZATION,
    PUBLIC
}
