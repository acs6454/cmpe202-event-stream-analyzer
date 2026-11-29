package edu.sjsu.cmpe202.eventstream.cli;

/** A user-facing command-line error (bad or missing arguments, unreadable input). */
public final class CliException extends Exception {
    public CliException(String message) {
        super(message);
    }
}
