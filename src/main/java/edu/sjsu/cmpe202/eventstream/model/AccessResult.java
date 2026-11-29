package edu.sjsu.cmpe202.eventstream.model;

import java.util.Optional;

/** Outcome of a badge / credential attempt. */
public enum AccessResult {
    GRANTED, DENIED;

    /** Exact (case-sensitive) lookup; empty for anything else. */
    public static Optional<AccessResult> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        for (AccessResult r : values()) {
            if (r.name().equals(value)) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }
}
