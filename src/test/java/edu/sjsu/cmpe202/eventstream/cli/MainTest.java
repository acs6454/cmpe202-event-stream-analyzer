package edu.sjsu.cmpe202.eventstream.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** End-to-end tests through the CLI entry point (no System.exit). */
class MainTest {

    private static final String SAMPLE = """
            ts=2024-05-10T08:00:00Z sensor=temperature_celsius device=thermostat-01 reading=21.5
            ts=2024-05-10T08:00:05Z severity=INFO device=thermostat-01 msg="Heartbeat OK"
            ts=2024-05-10T08:00:10Z user=user-42 door=door-A result=DENIED duration_ms=30
            ts=2024-05-10T08:00:15Z sensor=humidity_percent device=hygro-02 reading=45
            ts=2024-05-10T08:00:20Z severity=ERROR device=door-lock-07 msg="Latch jammed" code=E41
            ts=2024-05-10T08:00:25Z user=user-42 door=door-A result=DENIED duration_ms=28
            ts=2024-05-10T08:00:30Z sensor=temperature_celsius device=thermostat-02 reading=25.0
            ts=2024-05-10T08:00:35Z severity=WARN device=thermostat-01 msg="Temp drifting"
            ts=2024-05-10T08:00:40Z user=user-17 door=door-B result=GRANTED duration_ms=12
            ts=2024-05-10T08:00:45Z user=user-42 door=door-A result=DENIED duration_ms=35
            ts=2024-05-10T08:00:50Z ###CORRUPTED LINE### !!!
            ts=2024-05-10T08:00:55Z sensor=temperature_celsius device=thermostat-01 reading=abc
            ts=2024-05-10T08:01:00Z severity=CRITICAL device=door-lock-07 msg="Tamper detected"
            ts=2024-05-10T08:01:05Z user=user-08 door=door-A result=GRANTED duration_ms=18
            """;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();
    private final ObjectMapper mapper = new ObjectMapper();

    private int run(String... args) {
        return Main.run(args, new PrintStream(out, true), new PrintStream(err, true));
    }

    @Test
    void sampleFileProducesExpectedOutputs(@TempDir Path dir) throws Exception {
        Path input = Files.writeString(dir.resolve("events.txt"), SAMPLE);
        Path outDir = dir.resolve("results"); // does not exist yet -> created

        assertEquals(0, run("--file", input.toString(), "--outdir", outDir.toString()));
        assertTrue(out.toString().contains("14 lines: 12 classified, 2 skipped"));

        JsonNode sensors = mapper.readTree(outDir.resolve("sensors.json").toFile());
        JsonNode temp = sensors.get("temperature_celsius");
        assertEquals(2, temp.get("count").asInt());
        assertEquals(21.5, temp.get("minimum").asDouble());
        assertEquals(23.3, temp.get("median").asDouble());
        assertEquals(23.3, temp.get("average").asDouble());
        assertEquals(25, temp.get("maximum").asDouble());
        assertEquals(1.8, temp.get("std_dev").asDouble());
        assertEquals(1, sensors.get("humidity_percent").get("count").asInt());

        JsonNode devices = mapper.readTree(outDir.resolve("devices.json").toFile());
        assertEquals(1, devices.at("/by_severity/CRITICAL").asInt());
        assertEquals("CRITICAL", devices.at("/by_device/door-lock-07/most_frequent_severity").asText());
        assertEquals("WARN", devices.at("/by_device/thermostat-01/most_frequent_severity").asText());

        JsonNode access = mapper.readTree(outDir.resolve("access.json").toFile());
        assertEquals(18, access.at("/door-A/decision_times/min").asInt());
        assertEquals(28, access.at("/door-A/decision_times/50_percentile").asInt());
        assertEquals(35, access.at("/door-A/decision_times/max").asInt());
        assertEquals(3, access.at("/door-A/results/DENIED").asInt());
        assertEquals("user-42", access.at("/door-A/flagged_users/0").asText());
        assertEquals(0, access.at("/door-B/flagged_users").size());
    }

    @Test
    void allThreeFilesAreWrittenAsEmptyObjectsWhenNothingClassifies(@TempDir Path dir) throws Exception {
        Path input = Files.writeString(dir.resolve("junk.txt"), "garbage\n\nts=1 ###\n");
        assertEquals(0, run("--file", input.toString(), "--outdir", dir.toString()));
        for (String name : new String[]{"sensors.json", "devices.json", "access.json"}) {
            assertEquals("{}\n", Files.readString(dir.resolve(name)), name);
        }
    }

    @Test
    void emptyInputFileStillProducesAllOutputs(@TempDir Path dir) throws Exception {
        Path input = Files.writeString(dir.resolve("empty.txt"), "");
        assertEquals(0, run("--file", input.toString(), "--outdir", dir.toString()));
        assertTrue(Files.exists(dir.resolve("sensors.json")));
        assertTrue(Files.exists(dir.resolve("devices.json")));
        assertTrue(Files.exists(dir.resolve("access.json")));
    }

    @Test
    void missingFileArgumentIsAnError() {
        int code = run("--outdir", "x");
        assertNotEquals(0, code);
        assertTrue(err.toString().contains("Missing required argument --file"));
    }

    @Test
    void nonexistentFileIsAnError(@TempDir Path dir) {
        int code = run("--file", dir.resolve("nope.txt").toString());
        assertNotEquals(0, code);
        assertTrue(err.toString().contains("Input file not found"));
        assertFalse(Files.exists(dir.resolve("sensors.json")));
    }

    @Test
    void flagWithoutValueAndUnknownFlagsAreErrors() {
        assertNotEquals(0, run("--file"));
        assertNotEquals(0, run("--bogus"));
        assertTrue(err.toString().contains("Missing value for --file"));
        assertTrue(err.toString().contains("Unknown argument: --bogus"));
    }

    @Test
    void directoryAsInputIsAnError(@TempDir Path dir) {
        assertNotEquals(0, run("--file", dir.toString()));
        assertTrue(err.toString().contains("not a readable file"));
    }
}
