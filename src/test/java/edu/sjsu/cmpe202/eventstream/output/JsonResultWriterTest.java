package edu.sjsu.cmpe202.eventstream.output;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonResultWriterTest {

    private final JsonResultWriter writer = new JsonResultWriter();

    @Test
    void emptyResultIsWrittenAsEmptyObject(@TempDir Path dir) throws Exception {
        Path file = writer.write(dir, "sensors", Map.of());
        assertEquals(dir.resolve("sensors.json"), file);
        assertEquals("{}\n", Files.readString(file));
    }

    @Test
    void prettyPrintsWithTwoSpaceIndentAndIntegersWithoutDecimalPoint() throws Exception {
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("count", 2);
        inner.put("average", 45L);
        inner.put("std_dev", 2.7);
        inner.put("flagged_users", List.of("user-42"));
        inner.put("none", List.of());
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("humidity_percent", inner);

        String expected = """
                {
                  "humidity_percent": {
                    "count": 2,
                    "average": 45,
                    "std_dev": 2.7,
                    "flagged_users": [
                      "user-42"
                    ],
                    "none": []
                  }
                }
                """;
        assertEquals(expected, writer.toJson(root));
    }
}
