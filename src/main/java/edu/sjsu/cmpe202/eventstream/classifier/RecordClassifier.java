package edu.sjsu.cmpe202.eventstream.classifier;

import edu.sjsu.cmpe202.eventstream.model.EventRecord;

import java.util.Map;
import java.util.Optional;

/**
 * Chain of Responsibility handler: each classifier recognises one record type and passes
 * anything it does not recognise to the next handler. The end of the chain answers
 * "unclassified" (empty), which the analyzer treats as "skip silently".
 *
 * <p>{@link #classify(Map)} is a Template Method: the delegation logic is fixed here and
 * subclasses only supply {@link #tryClassify(Map)}.
 */
public abstract class RecordClassifier {

    private RecordClassifier next;

    /** Links {@code next} after this handler and returns it, so chains read left to right. */
    public final RecordClassifier linkWith(RecordClassifier next) {
        this.next = next;
        return next;
    }

    /** Template method: try this handler, otherwise delegate down the chain. */
    public final Optional<EventRecord> classify(Map<String, String> fields) {
        Optional<EventRecord> mine = tryClassify(fields);
        if (mine.isPresent()) {
            return mine;
        }
        return next == null ? Optional.empty() : next.classify(fields);
    }

    /** Hook: build this handler's record type if {@code fields} qualify, else empty. */
    protected abstract Optional<EventRecord> tryClassify(Map<String, String> fields);

    /** Convenience: links the given handlers in order and returns the head of the chain. */
    public static RecordClassifier chain(RecordClassifier first, RecordClassifier... rest) {
        RecordClassifier current = first;
        for (RecordClassifier c : rest) {
            current = current.linkWith(c);
        }
        return first;
    }
}
