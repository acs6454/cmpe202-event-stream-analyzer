package edu.sjsu.cmpe202.eventstream.classifier;

import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.regex.Pattern;

/** Strict validation of numeric field values (shared by the classifiers). */
final class FieldValues {

    /** Plain decimal number, optional sign and exponent. Rejects NaN, Infinity, hex, "1.5f". */
    private static final Pattern DECIMAL =
            Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?");
    /** Non-negative integer (a decision time cannot be negative). */
    private static final Pattern NON_NEGATIVE_INT = Pattern.compile("\\d+");

    private FieldValues() {
    }

    static OptionalDouble parseDecimal(String value) {
        if (value == null || !DECIMAL.matcher(value).matches()) {
            return OptionalDouble.empty();
        }
        double d = Double.parseDouble(value);
        return Double.isFinite(d) ? OptionalDouble.of(d) : OptionalDouble.empty();
    }

    static OptionalLong parseNonNegativeInt(String value) {
        if (value == null || !NON_NEGATIVE_INT.matcher(value).matches()) {
            return OptionalLong.empty();
        }
        try {
            return OptionalLong.of(Long.parseLong(value));
        } catch (NumberFormatException overflow) {
            return OptionalLong.empty();
        }
    }

    static boolean isPresent(String value) {
        return value != null && !value.isEmpty();
    }
}
