package edu.sjsu.cmpe202.eventstream.aggregator;

import edu.sjsu.cmpe202.eventstream.model.SensorReading;
import edu.sjsu.cmpe202.eventstream.stats.Statistics;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Per sensor: count, minimum, median, average, maximum and population std dev. */
public final class SensorAggregator extends TypedAggregator<SensorReading> {

    public static final String NAME = "sensors";

    private final Map<String, List<Double>> readingsBySensor = new TreeMap<>();

    public SensorAggregator() {
        super(SensorReading.class, NAME);
    }

    @Override
    protected void accept(SensorReading record) {
        readingsBySensor.computeIfAbsent(record.sensor(), k -> new ArrayList<>()).add(record.reading());
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> out = new LinkedHashMap<>();
        readingsBySensor.forEach((sensor, readings) -> {
            double[] values = readings.stream().mapToDouble(Double::doubleValue).toArray();
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", values.length);
            stats.put("minimum", Statistics.roundToOneDecimal(Statistics.min(values)));
            stats.put("median", Statistics.roundToOneDecimal(Statistics.median(values)));
            stats.put("average", Statistics.roundToOneDecimal(Statistics.mean(values)));
            stats.put("maximum", Statistics.roundToOneDecimal(Statistics.max(values)));
            stats.put("std_dev", Statistics.roundToOneDecimal(Statistics.populationStdDev(values)));
            out.put(sensor, stats);
        });
        return out;
    }
}
