package edu.sjsu.cmpe202.eventstream.classifier;

import edu.sjsu.cmpe202.eventstream.model.AccessRecord;
import edu.sjsu.cmpe202.eventstream.model.AccessResult;
import edu.sjsu.cmpe202.eventstream.model.EventRecord;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;

/** Recognises lines with {@code user}, {@code door}, {@code result} and integer {@code duration_ms}. */
public final class AccessRecordClassifier extends RecordClassifier {

    @Override
    protected Optional<EventRecord> tryClassify(Map<String, String> fields) {
        String user = fields.get("user");
        String door = fields.get("door");
        if (!FieldValues.isPresent(user) || !FieldValues.isPresent(door)) {
            return Optional.empty();
        }
        Optional<AccessResult> result = AccessResult.parse(fields.get("result"));
        OptionalLong duration = FieldValues.parseNonNegativeInt(fields.get("duration_ms"));
        if (result.isEmpty() || duration.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new AccessRecord(user, door, result.get(), duration.getAsLong()));
    }
}
