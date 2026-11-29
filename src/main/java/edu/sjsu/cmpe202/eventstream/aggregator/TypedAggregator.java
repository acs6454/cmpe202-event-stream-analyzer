package edu.sjsu.cmpe202.eventstream.aggregator;

import edu.sjsu.cmpe202.eventstream.model.EventRecord;

import java.util.Objects;

/**
 * Base class that does the type check and cast once, so concrete aggregators work with
 * their own record type only.
 */
public abstract class TypedAggregator<T extends EventRecord> implements Aggregator {

    private final Class<T> recordType;
    private final String name;

    protected TypedAggregator(Class<T> recordType, String name) {
        this.recordType = Objects.requireNonNull(recordType);
        this.name = Objects.requireNonNull(name);
    }

    @Override
    public final String name() {
        return name;
    }

    @Override
    public final boolean accepts(EventRecord record) {
        return recordType.isInstance(record);
    }

    @Override
    public final void add(EventRecord record) {
        if (accepts(record)) {
            accept(recordType.cast(record));
        }
    }

    /** Adds one record of this aggregator's type. */
    protected abstract void accept(T record);
}
