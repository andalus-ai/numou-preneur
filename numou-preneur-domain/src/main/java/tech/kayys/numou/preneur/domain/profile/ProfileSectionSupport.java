package tech.kayys.numou.preneur.domain.profile;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

final class ProfileSectionSupport {
    private ProfileSectionSupport() { }

    static String required(String value, String field, int max) {
        Objects.requireNonNull(value, field);
        String normalized = value.trim();
        if (normalized.isBlank() || normalized.length() > max) {
            throw new IllegalArgumentException(field + " must contain 1-" + max + " characters");
        }
        return normalized;
    }

    static List<String> values(List<String> values, String field, int maxItems, int maxLength) {
        Objects.requireNonNull(values, field);
        if (values.size() > maxItems) throw new IllegalArgumentException(field + " cannot contain more than " + maxItems + " values");
        List<String> normalized = values.stream()
                .map(value -> required(value, field + " item", maxLength))
                .toList();
        Set<String> unique = new HashSet<>(normalized);
        if (unique.size() != normalized.size()) throw new IllegalArgumentException(field + " cannot contain duplicates");
        return normalized;
    }
}
