package edu.sjsu.cmpe202.eventstream.output;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * Strategy for persisting one aggregated result set. Implementations own a file format
 * (JSON today; CSV could be added alongside without touching the aggregators).
 */
public interface ResultWriter {

    /**
     * Writes {@code result} into {@code outDir} under a file derived from {@code name}.
     *
     * @return the file that was written
     */
    Path write(Path outDir, String name, Map<String, Object> result) throws IOException;
}
