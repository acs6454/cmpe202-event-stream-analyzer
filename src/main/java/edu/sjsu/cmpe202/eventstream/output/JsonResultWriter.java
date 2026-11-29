package edu.sjsu.cmpe202.eventstream.output;

import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.core.util.Separators;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Writes {@code <name>.json}, pretty-printed with 2-space indentation. An empty result is
 * written as {@code {}}.
 */
public final class JsonResultWriter implements ResultWriter {

    private final ObjectWriter writer;

    public JsonResultWriter() {
        DefaultIndenter indenter = new DefaultIndenter("  ", "\n");
        Separators separators = Separators.createDefaultInstance()
                .withObjectFieldValueSpacing(Separators.Spacing.AFTER) // "key": value
                .withObjectEmptySeparator("")                          // {} not { }
                .withArrayEmptySeparator("");                          // [] not [ ]
        DefaultPrettyPrinter printer = new DefaultPrettyPrinter(separators)
                .withObjectIndenter(indenter)
                .withArrayIndenter(indenter);
        this.writer = new ObjectMapper().writer(printer);
    }

    /** Serialises {@code result} to the exact text that {@link #write} puts on disk. */
    public String toJson(Map<String, Object> result) throws IOException {
        return writer.writeValueAsString(result) + "\n";
    }

    @Override
    public Path write(Path outDir, String name, Map<String, Object> result) throws IOException {
        Path file = outDir.resolve(name + ".json");
        Files.writeString(file, toJson(result), StandardCharsets.UTF_8);
        return file;
    }
}
