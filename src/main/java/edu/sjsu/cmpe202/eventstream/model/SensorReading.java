package edu.sjsu.cmpe202.eventstream.model;

import java.util.Objects;

/** A numeric measurement reported by a sensor. */
public record SensorReading(String sensor, double reading) implements EventRecord {
    public SensorReading {
        Objects.requireNonNull(sensor, "sensor");
    }
}
