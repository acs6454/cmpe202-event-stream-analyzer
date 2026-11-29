package edu.sjsu.cmpe202.eventstream.model;

import java.util.Objects;

/** A badge / credential attempt at a door and how long the system took to decide. */
public record AccessRecord(String user, String door, AccessResult result, long durationMs)
        implements EventRecord {
    public AccessRecord {
        Objects.requireNonNull(user, "user");
        Objects.requireNonNull(door, "door");
        Objects.requireNonNull(result, "result");
    }
}
