package edu.sjsu.cmpe202.eventstream.model;

/**
 * Marker for any classified record. Each record type is an immutable Java record.
 * Sealed so the compiler knows the full set of built-in types; add a new type to the
 * {@code permits} list when extending (e.g. NetworkLog).
 */
public sealed interface EventRecord permits SensorReading, DeviceEvent, AccessRecord {
}
