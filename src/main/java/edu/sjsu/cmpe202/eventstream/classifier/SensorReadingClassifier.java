package edu.sjsu.cmpe202.eventstream.classifier;

import edu.sjsu.cmpe202.eventstream.model.EventRecord;
import edu.sjsu.cmpe202.eventstream.model.SensorReading;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/** Recognises lines with a {@code sensor} key and a numeric {@code reading}. */
public final class SensorReadingClassifier extends RecordClassifier {

    @Override
    protected Optional<EventRecord> tryClassify(Map<String, String> fields) {
        String sensor = fields.get("sensor");
        if (!FieldValues.isPresent(sensor)) {
            return Optional.empty();
        }
        OptionalDouble reading = FieldValues.parseDecimal(fields.get("reading"));
        if (reading.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new SensorReading(sensor, reading.getAsDouble()));
    }
}
