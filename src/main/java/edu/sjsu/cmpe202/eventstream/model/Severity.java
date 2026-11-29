package edu.sjsu.cmpe202.eventstream.model;

import java.util.Optional;

/** Device event severity, declared from highest to lowest. */
public enum Severity {
    CRITICAL, ERROR, WARN, INFO;

    /** Exact (case-sensitive) lookup; empty for anything that is not a valid severity. */
    public static Optional<Severity> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        for (Severity s : values()) {
            if (s.name().equals(value)) {
                return Optional.of(s);
            }
        }
        return Optional.empty();
    }

    /** True when this severity ranks above {@code other} (CRITICAL &gt; ERROR &gt; WARN &gt; INFO). */
    public boolean isHigherThan(Severity other) {
        return ordinal() < other.ordinal();
    }
}
