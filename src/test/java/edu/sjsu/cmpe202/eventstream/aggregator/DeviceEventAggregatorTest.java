package edu.sjsu.cmpe202.eventstream.aggregator;

import edu.sjsu.cmpe202.eventstream.model.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceEventAggregatorTest {

    private static DeviceEvent ev(String device, Severity s) {
        return new DeviceEvent(device, s);
    }

    @Test
    @SuppressWarnings("unchecked")
    void countsBySeverityAndByDevice() {
        DeviceEventAggregator agg = new DeviceEventAggregator();
        agg.add(ev("thermostat-01", Severity.INFO));
        agg.add(ev("thermostat-01", Severity.INFO));
        agg.add(ev("thermostat-01", Severity.INFO));
        agg.add(ev("thermostat-01", Severity.WARN));
        agg.add(ev("door-lock-07", Severity.ERROR));
        agg.add(ev("door-lock-07", Severity.ERROR));
        agg.add(ev("door-lock-07", Severity.CRITICAL));

        Map<String, Object> result = agg.result();
        assertEquals(Map.of("CRITICAL", 1, "ERROR", 2, "WARN", 1, "INFO", 3), result.get("by_severity"));
        Map<String, Object> byDevice = (Map<String, Object>) result.get("by_device");
        assertEquals(Map.of("total", 4, "most_frequent_severity", "INFO"), byDevice.get("thermostat-01"));
        assertEquals(Map.of("total", 3, "most_frequent_severity", "ERROR"), byDevice.get("door-lock-07"));
    }

    @Test
    void tieGoesToTheHighestSeverity() {
        Map<Severity, Integer> counts = new EnumMap<>(Severity.class);
        counts.put(Severity.INFO, 2);
        counts.put(Severity.WARN, 2);
        counts.put(Severity.ERROR, 1);
        assertEquals(Severity.WARN, DeviceEventAggregator.mostFrequent(counts));

        counts.put(Severity.CRITICAL, 2);
        assertEquals(Severity.CRITICAL, DeviceEventAggregator.mostFrequent(counts));
    }

    @Test
    void severitiesWithNoEventsReportZeroAndNoEventsMeansEmptyResult() {
        DeviceEventAggregator empty = new DeviceEventAggregator();
        assertTrue(empty.result().isEmpty());

        DeviceEventAggregator agg = new DeviceEventAggregator();
        agg.add(ev("d", Severity.WARN));
        assertEquals(Map.of("CRITICAL", 0, "ERROR", 0, "WARN", 1, "INFO", 0), agg.result().get("by_severity"));
    }
}
