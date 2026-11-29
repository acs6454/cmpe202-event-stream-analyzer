package edu.sjsu.cmpe202.eventstream.parser;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Parses lines of space-separated {@code key=value} pairs. A value containing spaces is
 * wrapped in double quotes ({@code msg="Heartbeat OK"}); escaped quotes are not supported.
 *
 * <p>A line is rejected (empty result) when any token is malformed: a token with no
 * {@code =}, an empty key, or an unterminated quoted value. If a key repeats, the last
 * value wins.
 */
public final class KeyValueLineParser implements LineParser {

    @Override
    public Optional<Map<String, String>> parse(String line) {
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }
        Map<String, String> fields = new LinkedHashMap<>();
        int i = 0;
        int n = line.length();
        while (i < n) {
            // skip whitespace between tokens
            while (i < n && Character.isWhitespace(line.charAt(i))) {
                i++;
            }
            if (i >= n) {
                break;
            }
            // key: everything up to '='; whitespace before '=' means a malformed token
            int keyStart = i;
            while (i < n && line.charAt(i) != '=' && !Character.isWhitespace(line.charAt(i))) {
                i++;
            }
            if (i >= n || line.charAt(i) != '=' || i == keyStart) {
                return Optional.empty();
            }
            String key = line.substring(keyStart, i);
            i++; // consume '='

            String value;
            if (i < n && line.charAt(i) == '"') {
                int close = line.indexOf('"', i + 1);
                if (close < 0) {
                    return Optional.empty(); // unterminated quote
                }
                value = line.substring(i + 1, close);
                i = close + 1;
                // a closing quote must end the token
                if (i < n && !Character.isWhitespace(line.charAt(i))) {
                    return Optional.empty();
                }
            } else {
                int valueStart = i;
                while (i < n && !Character.isWhitespace(line.charAt(i))) {
                    i++;
                }
                value = line.substring(valueStart, i);
            }
            fields.put(key, value);
        }
        return fields.isEmpty() ? Optional.empty() : Optional.of(Collections.unmodifiableMap(fields));
    }
}
