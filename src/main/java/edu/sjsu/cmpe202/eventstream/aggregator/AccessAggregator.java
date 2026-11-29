package edu.sjsu.cmpe202.eventstream.aggregator;

import edu.sjsu.cmpe202.eventstream.model.AccessRecord;
import edu.sjsu.cmpe202.eventstream.model.AccessResult;
import edu.sjsu.cmpe202.eventstream.stats.Statistics;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Per door: min / p50 / p90 / p99 / max decision time (nearest-rank), GRANTED vs DENIED
 * counts, and users with {@value #FLAG_THRESHOLD} or more denied attempts on that door.
 */
public final class AccessAggregator extends TypedAggregator<AccessRecord> {

    public static final String NAME = "access";
    static final int FLAG_THRESHOLD = 3;

    private final Map<String, DoorStats> byDoor = new TreeMap<>();

    public AccessAggregator() {
        super(AccessRecord.class, NAME);
    }

    @Override
    protected void accept(AccessRecord record) {
        byDoor.computeIfAbsent(record.door(), k -> new DoorStats()).add(record);
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> out = new LinkedHashMap<>();
        byDoor.forEach((door, stats) -> out.put(door, stats.toResult()));
        return out;
    }

    private static final class DoorStats {
        private final List<Long> durations = new ArrayList<>();
        private final Map<AccessResult, Integer> results = new EnumMap<>(AccessResult.class);
        private final Map<String, Integer> deniedByUser = new TreeMap<>();

        void add(AccessRecord r) {
            durations.add(r.durationMs());
            results.merge(r.result(), 1, Integer::sum);
            if (r.result() == AccessResult.DENIED) {
                deniedByUser.merge(r.user(), 1, Integer::sum);
            }
        }

        Map<String, Object> toResult() {
            List<Long> sorted = new ArrayList<>(durations);
            sorted.sort(null);

            Map<String, Object> times = new LinkedHashMap<>();
            times.put("min", sorted.get(0));
            times.put("50_percentile", Statistics.nearestRankPercentile(sorted, 50));
            times.put("90_percentile", Statistics.nearestRankPercentile(sorted, 90));
            times.put("99_percentile", Statistics.nearestRankPercentile(sorted, 99));
            times.put("max", sorted.get(sorted.size() - 1));

            Map<String, Object> counts = new LinkedHashMap<>();
            for (AccessResult r : AccessResult.values()) {
                counts.put(r.name(), results.getOrDefault(r, 0));
            }

            List<String> flagged = new ArrayList<>();
            deniedByUser.forEach((user, denied) -> {
                if (denied >= FLAG_THRESHOLD) {
                    flagged.add(user);
                }
            });

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("decision_times", times);
            out.put("results", counts);
            out.put("flagged_users", flagged);
            return out;
        }
    }
}
