package tech.kayys.numou.preneur.domain.profile;

/**
 * Lifecycle state of a Preneur-owned professional profile.
 * ARCHIVED is reversible and does not imply deletion or data-retention expiry.
 */
public enum ProfileStatus {
    ACTIVE,
    ARCHIVED
}
