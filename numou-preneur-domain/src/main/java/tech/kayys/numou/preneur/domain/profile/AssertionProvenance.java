package tech.kayys.numou.preneur.domain.profile;

/** Where a claim originated; provenance is not itself proof of truth. */
public enum AssertionProvenance {
    SELF_DECLARED,
    ORGANIZATION_ATTESTATION,
    DOCUMENT_REFERENCE,
    PUBLIC_REGISTRY
}
