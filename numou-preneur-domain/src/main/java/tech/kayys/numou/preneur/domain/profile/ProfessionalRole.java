package tech.kayys.numou.preneur.domain.profile;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** Descriptive profile classification, not a security role or legal appointment. */
public record ProfessionalRole(String code, String label) {
    private static final Pattern CODE = Pattern.compile("[A-Z][A-Z0-9_]{1,63}");

    public ProfessionalRole {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(label, "label");
        code = code.trim().toUpperCase(Locale.ROOT);
        label = label.trim();
        if (!CODE.matcher(code).matches()) {
            throw new IllegalArgumentException("Role code must be 2-64 uppercase letters, digits or underscores");
        }
        if (label.isBlank() || label.length() > 100) {
            throw new IllegalArgumentException("Role label must contain 1-100 characters");
        }
    }
}
