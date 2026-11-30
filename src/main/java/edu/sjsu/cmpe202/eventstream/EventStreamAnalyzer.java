package edu.sjsu.cmpe202.eventstream;

import edu.sjsu.cmpe202.eventstream.aggregator.Aggregator;
import edu.sjsu.cmpe202.eventstream.classifier.RecordClassifier;
import edu.sjsu.cmpe202.eventstream.cli.Main;
import edu.sjsu.cmpe202.eventstream.output.ResultWriter;
import edu.sjsu.cmpe202.eventstream.parser.LineParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Orchestrates the pipeline: parse -&gt; classify -&gt; aggregate -&gt; write. Each stage is an
 * injected abstraction, so this class never changes when a record type or format is added.
 *
 * <p>It is also the JAR's main class: {@link #main(String[])} delegates to the CLI in {@link Main}.
 */
public final class EventStreamAnalyzer {

    private final LineParser parser;
    private final RecordClassifier classifier;
    private final List<Aggregator> aggregators;
    private final List<ResultWriter> writers;

    private long linesRead;
    private long linesClassified;

    /** Application entry point: {@code java -jar ... --file events.txt [--outdir results/]}. */
    public static void main(String[] args) {
        System.exit(Main.run(args, System.out, System.err));
    }

    public EventStreamAnalyzer(LineParser parser, RecordClassifier classifier,
                               List<Aggregator> aggregators, List<ResultWriter> writers) {
        this.parser = Objects.requireNonNull(parser);
        this.classifier = Objects.requireNonNull(classifier);
        this.aggregators = List.copyOf(aggregators);
        this.writers = List.copyOf(writers);
    }

    /** Feeds one raw line through parse/classify/aggregate. Bad lines are skipped silently. */
    public void process(String line) {
        linesRead++;
        parser.parse(line)
                .flatMap(classifier::classify)
                .ifPresent(record -> {
                    linesClassified++;
                    for (Aggregator a : aggregators) {
                        a.add(record);
                    }
                });
    }

    /** Processes every line of {@code input} (UTF-8; undecodable bytes are replaced). */
    public void processFile(Path input) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(input), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                process(line);
            }
        }
    }

    /** Aggregated results keyed by aggregator name, in registration order. */
    public Map<String, Map<String, Object>> results() {
        Map<String, Map<String, Object>> out = new LinkedHashMap<>();
        for (Aggregator a : aggregators) {
            out.put(a.name(), a.result());
        }
        return out;
    }

    /** Writes every result set with every writer; returns the files written. */
    public List<Path> writeResults(Path outDir) throws IOException {
        Files.createDirectories(outDir);
        List<Path> written = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> e : results().entrySet()) {
            for (ResultWriter w : writers) {
                written.add(w.write(outDir, e.getKey(), e.getValue()));
            }
        }
        return written;
    }

    public long linesRead() {
        return linesRead;
    }

    public long linesClassified() {
        return linesClassified;
    }

    public long linesSkipped() {
        return linesRead - linesClassified;
    }
}
