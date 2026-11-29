package edu.sjsu.cmpe202.eventstream.model;

import java.util.Objects;

/** A state change or alert raised by a device. */
public record DeviceEvent(String device, Severity severity) implements EventRecord {
    public DeviceEvent {
        Objects.requireNonNull(device, "device");
        Objects.requireNonNull(severity, "severity");
    }
}
