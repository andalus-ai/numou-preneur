package tech.kayys.numou.preneur.domain.profile;

import java.util.Locale;
import java.util.Objects;

/** A declared skill. Verification and endorsement evidence are separate concepts. */
public record ProfessionalSkill(String code, String label, Proficiency proficiency) {
    public ProfessionalSkill {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(proficiency, "proficiency");
        code = code.trim().toUpperCase(Locale.ROOT);
        label = label.trim();
        if (code.isBlank() || code.length() > 80) {
            throw new IllegalArgumentException("Skill code must contain 1-80 characters");
        }
        if (label.isBlank() || label.length() > 120) {
            throw new IllegalArgumentException("Skill label must contain 1-120 characters");
        }
    }

    public enum Proficiency { BEGINNER, INTERMEDIATE, ADVANCED, EXPERT }
}
