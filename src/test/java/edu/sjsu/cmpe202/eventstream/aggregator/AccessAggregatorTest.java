package edu.sjsu.cmpe202.eventstream.aggregator;

import edu.sjsu.cmpe202.eventstream.model.AccessRecord;
import edu.sjsu.cmpe202.eventstream.model.AccessResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static edu.sjsu.cmpe202.eventstream.model.AccessResult.DENIED;
import static edu.sjsu.cmpe202.eventstream.model.AccessResult.GRANTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessAggregatorTest {

    private static AccessRecord rec(String user, String door, AccessResult r, long ms) {
        return new AccessRecord(user, door, r, ms);
    }

    @Test
    @SuppressWarnings("unchecked")
    void computesDecisionTimesResultsAndFlaggedUsers() {
        AccessAggregator agg = new AccessAggregator();
        long[] times = {60, 12, 45, 20, 18, 25, 30, 15}; // N = 8, unsorted on purpose
        AccessResult[] results = {GRANTED, GRANTED, DENIED, GRANTED, DENIED, GRANTED, DENIED, GRANTED};
        String[] users = {"user-1", "user-2", "user-42", "user-3", "user-42", "user-4", "user-42", "user-5"};
        for (int i = 0; i < times.length; i++) {
            agg.add(rec(users[i], "door-A", results[i], times[i]));
        }

        Map<String, Object> door = (Map<String, Object>) agg.result().get("door-A");
        // sorted: 12 15 18 20 25 30 45 60
        assertEquals(Map.of("min", 12L, "50_percentile", 20L, "90_percentile", 60L,
                "99_percentile", 60L, "max", 60L), door.get("decision_times"));
        assertEquals(Map.of("GRANTED", 5, "DENIED", 3), door.get("results"));
        assertEquals(List.of("user-42"), door.get("flagged_users"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void deniedAttemptsAreCountedPerDoorNotGlobally() {
        AccessAggregator agg = new AccessAggregator();
        agg.add(rec("u", "door-A", DENIED, 1));
        agg.add(rec("u", "door-A", DENIED, 1));
        agg.add(rec("u", "door-B", DENIED, 1));
        agg.add(rec("v", "door-B", DENIED, 1));
        agg.add(rec("v", "door-B", DENIED, 1));
        agg.add(rec("v", "door-B", DENIED, 1));
        agg.add(rec("v", "door-B", GRANTED, 1));

        Map<String, Object> a = (Map<String, Object>) agg.result().get("door-A");
        Map<String, Object> b = (Map<String, Object>) agg.result().get("door-B");
        assertEquals(List.of(), a.get("flagged_users"));     // only 2 on door-A
        assertEquals(List.of("v"), b.get("flagged_users"));  // u has 1, v has 3
        assertEquals(Map.of("GRANTED", 1, "DENIED", 4), b.get("results"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void singleRecordDoorHasAllPercentilesEqual() {
        AccessAggregator agg = new AccessAggregator();
        agg.add(rec("u", "door-B", GRANTED, 12));
        Map<String, Object> door = (Map<String, Object>) agg.result().get("door-B");
        assertEquals(Map.of("min", 12L, "50_percentile", 12L, "90_percentile", 12L,
                "99_percentile", 12L, "max", 12L), door.get("decision_times"));
        assertEquals(Map.of("GRANTED", 1, "DENIED", 0), door.get("results"));
    }

    @Test
    void emptyWhenNoRecords() {
        assertTrue(new AccessAggregator().result().isEmpty());
    }
}
