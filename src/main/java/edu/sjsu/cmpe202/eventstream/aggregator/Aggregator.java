package edu.sjsu.cmpe202.eventstream.aggregator;

import edu.sjsu.cmpe202.eventstream.model.EventRecord;

import java.util.Map;

/**
 * Strategy for summarising one record type. The analyzer offers every classified record to
 * every aggregator; each aggregator keeps only the records it {@link #accepts}. This keeps
 * the analyzer free of per-type if/else dispatch.
 */
public interface Aggregator {

    /** Logical name of the result set; also the output file's base name (e.g. "sensors"). */
    String name();

    boolean accepts(EventRecord record);

    /** Adds a record. Records this aggregator does not accept are ignored. */
    void add(EventRecord record);

    /** The aggregated result as a JSON-friendly tree (maps, lists, numbers, strings). */
    Map<String, Object> result();
}
