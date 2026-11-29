package edu.sjsu.cmpe202.eventstream.parser;

import java.util.Map;
import java.util.Optional;

/**
 * Strategy for turning one raw input line into a flat map of fields.
 * Implementations encapsulate an input format (key=value today, JSON Lines tomorrow);
 * classification works only on the resulting map, so it never depends on the format.
 */
public interface LineParser {

    /**
     * @param line one raw line of input (may be blank or garbage)
     * @return the parsed fields, or empty if the line is not well-formed for this format
     */
    Optional<Map<String, String>> parse(String line);
}
