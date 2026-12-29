package tech.kayys.numou.preneur.domain.profile;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProfessionalAssertionTest {
    private static final Instant DECLARED = Instant.parse("2026-12-29T00:00:00Z");
    private static final Instant SUBMITTED = DECLARED.plusSeconds(60);
    private static final Instant VERIFIED = SUBMITTED.plusSeconds(60);
    private static final Instant EXPIRES = VERIFIED.plusSeconds(3_600);

    @Test
    void selfDeclaredClaimIsNotVerifiedByDefault() {
        var assertion = declaration(AssertionProvenance.SELF_DECLARED, null);
        assertEquals(AssertionStatus.DECLARED, assertion.status());
        assertEquals(AssertionStatus.DECLARED, assertion.statusAt(VERIFIED));
        assertNull(assertion.verifiedAt());
    }

    @Test
    void nonSelfDeclaredClaimsRequireSourceReference() {
        assertThrows(IllegalArgumentException.class, () -> declaration(
                AssertionProvenance.ORGANIZATION_ATTESTATION, null));
    }

    @Test
    void submittedClaimCanBeVerifiedWithDecisionAndExpiry() {
        var verified = declaration(AssertionProvenance.DOCUMENT_REFERENCE, "document:evidence-123")
                .submit(SUBMITTED)
                .verify("review:case-456", VERIFIED, EXPIRES);

        assertEquals(AssertionStatus.VERIFIED, verified.status());
        assertEquals("review:case-456", verified.decisionReference());
        assertEquals(AssertionStatus.VERIFIED, verified.statusAt(EXPIRES.minusNanos(1)));
        assertEquals(AssertionStatus.EXPIRED, verified.statusAt(EXPIRES));
    }

    @Test
    void submittedClaimCanBeRejectedWithDecisionReference() {
        var rejected = declaration(AssertionProvenance.SELF_DECLARED, null)
                .submit(SUBMITTED)
                .reject("review:case-789", VERIFIED);

        assertEquals(AssertionStatus.REJECTED, rejected.status());
        assertEquals(VERIFIED, rejected.rejectedAt());
        assertThrows(IllegalStateException.class, () -> rejected.verify("case", VERIFIED, null));
    }

    @Test
    void verifiedClaimCanBeRevokedBeforeExpiry() {
        var verified = declaration(AssertionProvenance.PUBLIC_REGISTRY, "registry:entry-22")
                .submit(SUBMITTED)
                .verify("review:case-1", VERIFIED, EXPIRES);
        var revoked = verified.revoke("revocation:case-2", VERIFIED.plusSeconds(30));

        assertEquals(AssertionStatus.REVOKED, revoked.status());
        assertEquals(VERIFIED.plusSeconds(30), revoked.revokedAt());
        assertEquals(AssertionStatus.REVOKED, revoked.statusAt(VERIFIED.plusSeconds(31)));
    }

    @Test
    void decisionTransitionsRetainSubmissionTimeAndExposeDerivedExpiryWithoutMutatingState() {
        var submitted = declaration(AssertionProvenance.SELF_DECLARED, null).submit(SUBMITTED);
        var verified = submitted.verify("review:case-1", VERIFIED, EXPIRES);
        var rejected = submitted.reject("review:case-2", VERIFIED);

        assertEquals(SUBMITTED, verified.submittedAt());
        assertEquals(SUBMITTED, rejected.submittedAt());
        assertEquals(VERIFIED, verified.verifiedAt());
        assertEquals(VERIFIED, rejected.rejectedAt());
        assertEquals(AssertionStatus.EXPIRED, verified.statusAt(EXPIRES));
        assertEquals(AssertionStatus.VERIFIED, verified.status());
        assertEquals(AssertionStatus.REVOKED,
                verified.revoke("revocation:case-3", EXPIRES.minusSeconds(1)).status());
        assertThrows(IllegalStateException.class,
                () -> verified.revoke("revocation:too-late", EXPIRES));
    }

    @Test
    void cannotVerifyBeforeSubmissionOrWithInvalidExpiry() {
        var submitted = declaration(AssertionProvenance.SELF_DECLARED, null).submit(SUBMITTED);
        assertThrows(IllegalArgumentException.class, () -> submitted.verify("case", SUBMITTED.minusSeconds(1), null));
        assertThrows(IllegalArgumentException.class, () -> submitted.verify("case", VERIFIED, VERIFIED));
    }

    @Test
    void profileOwnsAssertionLifecycleAndRevision() {
        var profile = ProfessionalProfile.create(new ProfessionalProfileId(UUID.randomUUID()),
                "identity:person:synthetic", "Ada Lovelace", DECLARED);
        var assertion = declaration(AssertionProvenance.SELF_DECLARED, null);
        var withAssertion = profile.addAssertion(assertion, SUBMITTED);
        assertEquals(1, withAssertion.revision());
        assertEquals(1, withAssertion.assertions().size());

        var submitted = assertion.submit(SUBMITTED);
        var updated = withAssertion.replaceAssertion(submitted, VERIFIED);
        assertEquals(2, updated.revision());
        assertEquals(AssertionStatus.SUBMITTED, updated.assertions().get(0).status());
        assertThrows(IllegalArgumentException.class, () -> updated.addAssertion(submitted, VERIFIED));
    }

    @Test
    void assertionLifecycleCannotBeReplacedByAnEarlierOrTerminalAlternative() {
        var profile = ProfessionalProfile.create(new ProfessionalProfileId(UUID.randomUUID()),
                "identity:person:synthetic", "Ada Lovelace", DECLARED);
        var declared = declaration(AssertionProvenance.SELF_DECLARED, null);
        var withDeclared = profile.addAssertion(declared, DECLARED);
        var submitted = declared.submit(SUBMITTED);
        var withSubmitted = withDeclared.replaceAssertion(submitted, SUBMITTED);
        var verified = submitted.verify("review:verified", VERIFIED, EXPIRES);
        var withVerified = withSubmitted.replaceAssertion(verified, VERIFIED);

        assertThrows(IllegalArgumentException.class,
                () -> withVerified.replaceAssertion(submitted, VERIFIED.plusSeconds(1)));

        var rejected = submitted.reject("review:rejected", VERIFIED);
        assertThrows(IllegalArgumentException.class,
                () -> withVerified.replaceAssertion(rejected, VERIFIED.plusSeconds(1)));

        var withRejected = withSubmitted.replaceAssertion(rejected, VERIFIED);
        assertThrows(IllegalArgumentException.class,
                () -> withRejected.replaceAssertion(verified, EXPIRES));
    }

    @Test
    void newAssertionsMustBeDeclaredAndCannotBeBackdatedIntoFuture() {
        var profile = ProfessionalProfile.create(new ProfessionalProfileId(UUID.randomUUID()),
                "identity:person:synthetic", "Ada Lovelace", DECLARED);
        var submitted = declaration(AssertionProvenance.SELF_DECLARED, null).submit(SUBMITTED);
        var futureDeclared = ProfessionalAssertion.declare(new ProfessionalAssertionId(UUID.randomUUID()),
                ProfessionalAssertionKind.QUALIFICATION, "A qualification",
                AssertionProvenance.SELF_DECLARED, null, VERIFIED);

        assertThrows(IllegalArgumentException.class, () -> profile.addAssertion(submitted, VERIFIED));
        assertThrows(IllegalArgumentException.class, () -> profile.addAssertion(futureDeclared, SUBMITTED));
        assertEquals(0, profile.assertions().size());
        assertEquals(0, profile.revision());
    }

    @Test
    void assertionLifecycleCannotRewriteClaimOrProvenance() {
        var profile = ProfessionalProfile.create(new ProfessionalProfileId(UUID.randomUUID()),
                "identity:person:synthetic", "Ada Lovelace", DECLARED);
        var assertionId = new ProfessionalAssertionId(UUID.randomUUID());
        var original = ProfessionalAssertion.declare(assertionId,
                ProfessionalAssertionKind.ENTREPRENEUR_EXPERIENCE,
                "Founded a software company", AssertionProvenance.SELF_DECLARED, null, DECLARED);
        var withAssertion = profile.addAssertion(original, SUBMITTED);

        var submitted = original.submit(SUBMITTED);
        var changedStatement = ProfessionalAssertion.declare(assertionId,
                ProfessionalAssertionKind.ENTREPRENEUR_EXPERIENCE,
                "Founded several software companies", AssertionProvenance.SELF_DECLARED, null, DECLARED)
                .submit(SUBMITTED);
        var changedProvenance = ProfessionalAssertion.declare(assertionId,
                ProfessionalAssertionKind.ENTREPRENEUR_EXPERIENCE,
                "Founded a software company", AssertionProvenance.ORGANIZATION_ATTESTATION,
                "organization:attestation-1", DECLARED).submit(SUBMITTED);

        assertEquals(AssertionStatus.SUBMITTED,
                withAssertion.replaceAssertion(submitted, VERIFIED).assertions().get(0).status());
        assertThrows(IllegalArgumentException.class,
                () -> withAssertion.replaceAssertion(changedStatement, VERIFIED));
        assertThrows(IllegalArgumentException.class,
                () -> withAssertion.replaceAssertion(changedProvenance, VERIFIED));
    }

    @Test
    void archivedProfileCannotChangeAssertions() {
        var profile = ProfessionalProfile.create(new ProfessionalProfileId(UUID.randomUUID()),
                "identity:person:synthetic", "Ada Lovelace", DECLARED).archive(SUBMITTED);
        assertThrows(IllegalStateException.class,
                () -> profile.addAssertion(declaration(AssertionProvenance.SELF_DECLARED, null), VERIFIED));
    }


    @Test
    void profileRejectsAssertionLifecycleEventsAfterMutationTime() {
        var profile = ProfessionalProfile.create(new ProfessionalProfileId(UUID.randomUUID()),
                "identity:person:synthetic", "Ada Lovelace", DECLARED);
        var declared = declaration(AssertionProvenance.SELF_DECLARED, null);
        var withDeclared = profile.addAssertion(declared, DECLARED);
        var submitted = declared.submit(SUBMITTED);

        assertThrows(IllegalArgumentException.class,
                () -> withDeclared.replaceAssertion(submitted, SUBMITTED.minusNanos(1)));
        assertEquals(1, withDeclared.revision());
        assertEquals(AssertionStatus.DECLARED, withDeclared.assertions().get(0).status());

        var rejected = declared.submit(SUBMITTED).reject("review:reject", VERIFIED);
        assertThrows(IllegalArgumentException.class,
                () -> withDeclared.replaceAssertion(rejected, VERIFIED.minusNanos(1)));
    }

    @Test
    void revokedAssertionCannotBeRevokedAgainOrLoseItsRevocationTime() {
        var revoked = declaration(AssertionProvenance.PUBLIC_REGISTRY, "registry:entry-22")
                .submit(SUBMITTED)
                .verify("review:case-1", VERIFIED, EXPIRES)
                .revoke("revocation:case-2", VERIFIED.plusSeconds(30));

        assertThrows(IllegalStateException.class,
                () -> revoked.revoke("revocation:case-3", VERIFIED.plusSeconds(60)));
        assertEquals(VERIFIED.plusSeconds(30), revoked.revokedAt());
    }

    private ProfessionalAssertion declaration(AssertionProvenance provenance, String sourceReference) {
        return ProfessionalAssertion.declare(new ProfessionalAssertionId(UUID.randomUUID()),
                ProfessionalAssertionKind.ENTREPRENEUR_EXPERIENCE,
                "Founded and operated a software company", provenance, sourceReference, DECLARED);
    }
}
