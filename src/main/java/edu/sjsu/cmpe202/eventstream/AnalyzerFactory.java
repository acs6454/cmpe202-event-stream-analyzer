package edu.sjsu.cmpe202.eventstream;

import edu.sjsu.cmpe202.eventstream.aggregator.AccessAggregator;
import edu.sjsu.cmpe202.eventstream.aggregator.Aggregator;
import edu.sjsu.cmpe202.eventstream.aggregator.DeviceEventAggregator;
import edu.sjsu.cmpe202.eventstream.aggregator.SensorAggregator;
import edu.sjsu.cmpe202.eventstream.classifier.AccessRecordClassifier;
import edu.sjsu.cmpe202.eventstream.classifier.DeviceEventClassifier;
import edu.sjsu.cmpe202.eventstream.classifier.RecordClassifier;
import edu.sjsu.cmpe202.eventstream.classifier.SensorReadingClassifier;
import edu.sjsu.cmpe202.eventstream.output.JsonResultWriter;
import edu.sjsu.cmpe202.eventstream.output.ResultWriter;
import edu.sjsu.cmpe202.eventstream.parser.KeyValueLineParser;
import edu.sjsu.cmpe202.eventstream.parser.LineParser;

import java.util.List;

/**
 * Factory: the single place that knows which concrete parser, classifiers, aggregators and
 * writers make up the application. Supporting a new record type or format means editing
 * the wiring here and adding new classes — no existing class's logic changes.
 */
public final class AnalyzerFactory {

    private AnalyzerFactory() {
    }

    /** A fresh analyzer (aggregators are stateful, so never share one across runs). */
    public static EventStreamAnalyzer createDefault() {
        return new EventStreamAnalyzer(lineParser(), classifierChain(), aggregators(), writers());
    }

    static LineParser lineParser() {
        return new KeyValueLineParser();
    }

    /** Order matters only when a line qualifies for more than one type: first match wins. */
    static RecordClassifier classifierChain() {
        return RecordClassifier.chain(
                new SensorReadingClassifier(),
                new DeviceEventClassifier(),
                new AccessRecordClassifier());
    }

    static List<Aggregator> aggregators() {
        return List.of(new SensorAggregator(), new DeviceEventAggregator(), new AccessAggregator());
    }

    static List<ResultWriter> writers() {
        return List.of(new JsonResultWriter());
    }
}
