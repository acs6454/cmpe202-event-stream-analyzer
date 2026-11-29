package edu.sjsu.cmpe202.eventstream.classifier;

import edu.sjsu.cmpe202.eventstream.model.AccessRecord;
import edu.sjsu.cmpe202.eventstream.model.AccessResult;
import edu.sjsu.cmpe202.eventstream.model.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.model.EventRecord;
import edu.sjsu.cmpe202.eventstream.model.SensorReading;
import edu.sjsu.cmpe202.eventstream.model.Severity;
import edu.sjsu.cmpe202.eventstream.parser.KeyValueLineParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordClassifierTest {

    private final KeyValueLineParser parser = new KeyValueLineParser();
    private final RecordClassifier chain = RecordClassifier.chain(
            new SensorReadingClassifier(), new DeviceEventClassifier(), new AccessRecordClassifier());

    private Optional<EventRecord> classify(String line) {
        return parser.parse(line).flatMap(chain::classify);
    }

    @Test
    void classifiesSensorReadingIgnoringExtraKeys() {
        assertEquals(new SensorReading("temperature_celsius", 21.5),
                classify("ts=1 sensor=temperature_celsius device=thermostat-01 reading=21.5").orElseThrow());
    }

    @Test
    void classifiesDeviceEvent() {
        assertEquals(new DeviceEvent("door-lock-07", Severity.ERROR),
                classify("ts=1 severity=ERROR device=door-lock-07 msg=\"Latch jammed\" code=E41").orElseThrow());
    }

    @Test
    void classifiesAccessRecord() {
        assertEquals(new AccessRecord("user-42", "door-A", AccessResult.DENIED, 30),
                classify("ts=1 user=user-42 door=door-A result=DENIED duration_ms=30").orElseThrow());
    }

    @Test
    void sensorNamesAreNotLimitedToAFixedSet() {
        assertEquals(new SensorReading("co2_ppm", 812),
                classify("ts=1 sensor=co2_ppm reading=812").orElseThrow());
    }

    @Test
    void acceptsNegativeAndExponentReadings() {
        assertEquals(-3.5, ((SensorReading) classify("ts=1 sensor=t reading=-3.5").orElseThrow()).reading());
        assertEquals(1500.0, ((SensorReading) classify("ts=1 sensor=t reading=1.5e3").orElseThrow()).reading());
    }

    @Test
    void sensorWithBadReadingFallsThroughToDeviceEventIfItQualifies() {
        // reading is invalid, but severity + device make it a valid device event
        assertEquals(new DeviceEvent("d1", Severity.WARN),
                classify("ts=1 sensor=t reading=abc severity=WARN device=d1").orElseThrow());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ts=1 sensor=temperature_celsius device=thermostat-01 reading=abc", // non-numeric reading
            "ts=1 sensor=t reading=NaN",
            "ts=1 sensor=t reading=Infinity",
            "ts=1 sensor=t reading=0x10",
            "ts=1 sensor=t reading=1.5f",
            "ts=1 sensor=t",                                                  // missing reading
            "ts=1 reading=5",                                                 // missing sensor
            "ts=1 severity=DEBUG device=d1",                                  // unknown severity
            "ts=1 severity=info device=d1",                                   // case-sensitive
            "ts=1 severity=INFO",                                             // missing device
            "ts=1 user=u door=d result=MAYBE duration_ms=5",                  // bad result
            "ts=1 user=u door=d result=GRANTED duration_ms=1.5",              // non-integer duration
            "ts=1 user=u door=d result=GRANTED duration_ms=-5",               // negative duration
            "ts=1 user=u door=d result=GRANTED",                              // missing duration
            "ts=1 door=d result=GRANTED duration_ms=5",                       // missing user
            "ts=1 sensor= reading=5",                                         // empty sensor name
            "ts=1 msg=\"hello\""                                              // nothing recognisable
    })
    void unclassifiableLinesAreRejected(String line) {
        assertTrue(classify(line).isEmpty(), () -> "expected no classification for: " + line);
    }
}
