package edu.sjsu.cmpe202.eventstream.parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyValueLineParserTest {

    private final KeyValueLineParser parser = new KeyValueLineParser();

    @Test
    void parsesSimpleKeyValuePairs() {
        Map<String, String> f = parser.parse(
                "ts=2024-05-10T08:00:00Z sensor=temperature_celsius device=thermostat-01 reading=21.5").orElseThrow();
        assertEquals("2024-05-10T08:00:00Z", f.get("ts"));
        assertEquals("temperature_celsius", f.get("sensor"));
        assertEquals("thermostat-01", f.get("device"));
        assertEquals("21.5", f.get("reading"));
        assertEquals(4, f.size());
    }

    @Test
    void parsesQuotedValueContainingSpaces() {
        Map<String, String> f = parser.parse(
                "ts=1 severity=ERROR device=door-lock-07 msg=\"Latch jammed now\" code=E41").orElseThrow();
        assertEquals("Latch jammed now", f.get("msg"));
        assertEquals("E41", f.get("code"));
    }

    @Test
    void quotedValueMayContainEqualsSign() {
        Map<String, String> f = parser.parse("ts=1 msg=\"a=b c\" device=x").orElseThrow();
        assertEquals("a=b c", f.get("msg"));
        assertEquals("x", f.get("device"));
    }

    @Test
    void emptyQuotedAndUnquotedValuesAreAllowed() {
        Map<String, String> f = parser.parse("ts=1 msg=\"\" note=").orElseThrow();
        assertEquals("", f.get("msg"));
        assertEquals("", f.get("note"));
    }

    @Test
    void toleratesExtraWhitespaceAndTabs() {
        Map<String, String> f = parser.parse("  ts=1 \t sensor=a    reading=2  ").orElseThrow();
        assertEquals("a", f.get("sensor"));
        assertEquals("2", f.get("reading"));
    }

    @Test
    void laterDuplicateKeyWins() {
        assertEquals("2", parser.parse("ts=1 reading=1 reading=2").orElseThrow().get("reading"));
    }

    @Test
    void valueKeepsCharactersAfterFirstEquals() {
        assertEquals("a=b", parser.parse("ts=1 k=a=b").orElseThrow().get("k"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "ts=2024-05-10T08:00:50Z ###CORRUPTED LINE### !!!", // tokens without '='
            "ts=1 msg=\"never closed",                           // unterminated quote
            "ts=1 =value",                                       // empty key
            "ts=1 msg=\"closed\"junk",                           // junk glued to closing quote
            "just some words"
    })
    void rejectsBlankOrMalformedLines(String line) {
        assertTrue(parser.parse(line).isEmpty(), () -> "expected rejection of: " + line);
    }
}
