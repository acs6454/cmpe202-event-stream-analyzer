package edu.sjsu.cmpe202.eventstream.classifier;

import edu.sjsu.cmpe202.eventstream.model.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.model.EventRecord;
import edu.sjsu.cmpe202.eventstream.model.Severity;

import java.util.Map;
import java.util.Optional;

/** Recognises lines with a {@code device} key and a valid {@code severity}. */
public final class DeviceEventClassifier extends RecordClassifier {

    @Override
    protected Optional<EventRecord> tryClassify(Map<String, String> fields) {
        String device = fields.get("device");
        if (!FieldValues.isPresent(device)) {
            return Optional.empty();
        }
        return Severity.parse(fields.get("severity"))
                .map(severity -> new DeviceEvent(device, severity));
    }
}
