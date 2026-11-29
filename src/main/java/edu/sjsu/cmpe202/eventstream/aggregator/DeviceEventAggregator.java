package edu.sjsu.cmpe202.eventstream.aggregator;

import edu.sjsu.cmpe202.eventstream.model.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.model.Severity;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Counts events per severity, and per device the total plus the most frequent severity.
 * Ties go to the highest severity (CRITICAL &gt; ERROR &gt; WARN &gt; INFO).
 */
public final class DeviceEventAggregator extends TypedAggregator<DeviceEvent> {

    public static final String NAME = "devices";

    private final Map<Severity, Integer> bySeverity = new EnumMap<>(Severity.class);
    private final Map<String, Map<Severity, Integer>> byDevice = new TreeMap<>();

    public DeviceEventAggregator() {
        super(DeviceEvent.class, NAME);
    }

    @Override
    protected void accept(DeviceEvent record) {
        bySeverity.merge(record.severity(), 1, Integer::sum);
        byDevice.computeIfAbsent(record.device(), k -> new EnumMap<>(Severity.class))
                .merge(record.severity(), 1, Integer::sum);
    }

    @Override
    public Map<String, Object> result() {
        if (byDevice.isEmpty()) {
            return new LinkedHashMap<>();
        }
        Map<String, Object> severities = new LinkedHashMap<>();
        for (Severity s : Severity.values()) {
            severities.put(s.name(), bySeverity.getOrDefault(s, 0));
        }
        Map<String, Object> devices = new LinkedHashMap<>();
        byDevice.forEach((device, counts) -> {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("total", counts.values().stream().mapToInt(Integer::intValue).sum());
            entry.put("most_frequent_severity", mostFrequent(counts).name());
            devices.put(device, entry);
        });
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("by_severity", severities);
        out.put("by_device", devices);
        return out;
    }

    /** Highest count wins; ties resolved toward the higher severity. */
    static Severity mostFrequent(Map<Severity, Integer> counts) {
        Severity best = null;
        int bestCount = -1;
        // Severity.values() runs highest -> lowest, so a strict '>' keeps the higher one on ties.
        for (Severity s : Severity.values()) {
            int c = counts.getOrDefault(s, 0);
            if (c > bestCount) {
                best = s;
                bestCount = c;
            }
        }
        return best;
    }
}
