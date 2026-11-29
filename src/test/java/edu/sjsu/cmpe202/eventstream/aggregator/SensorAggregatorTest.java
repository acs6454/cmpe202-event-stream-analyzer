package edu.sjsu.cmpe202.eventstream.aggregator;

import edu.sjsu.cmpe202.eventstream.model.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.model.SensorReading;
import edu.sjsu.cmpe202.eventstream.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensorAggregatorTest {

    @Test
    @SuppressWarnings("unchecked")
    void computesAllStatisticsPerSensor() {
        SensorAggregator agg = new SensorAggregator();
        for (double v : new double[]{18.5, 21.0, 21.0, 25.0}) {
            agg.add(new SensorReading("temperature_celsius", v));
        }
        agg.add(new SensorReading("humidity_percent", 40));
        agg.add(new SensorReading("humidity_percent", 50));

        Map<String, Object> temp = (Map<String, Object>) agg.result().get("temperature_celsius");
        assertEquals(4, temp.get("count"));
        assertEquals(18.5, temp.get("minimum"));
        assertEquals(21L, temp.get("median"));
        assertEquals(21.4, temp.get("average"));   // 85.5 / 4 = 21.375 -> 21.4
        assertEquals(25L, temp.get("maximum"));
        assertEquals(2.3, temp.get("std_dev"));    // population std dev = 2.3049...

        Map<String, Object> hum = (Map<String, Object>) agg.result().get("humidity_percent");
        assertEquals(2, hum.get("count"));
        assertEquals(40L, hum.get("minimum"));
        assertEquals(45L, hum.get("median"));
        assertEquals(45L, hum.get("average"));
        assertEquals(50L, hum.get("maximum"));
        assertEquals(5L, hum.get("std_dev"));
    }

    @Test
    void ignoresOtherRecordTypesAndIsEmptyWithNoData() {
        SensorAggregator agg = new SensorAggregator();
        agg.add(new DeviceEvent("d", Severity.INFO));
        assertTrue(agg.result().isEmpty());
        assertEquals("sensors", agg.name());
    }
}
