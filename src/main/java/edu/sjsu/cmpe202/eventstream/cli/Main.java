package edu.sjsu.cmpe202.eventstream.cli;

import edu.sjsu.cmpe202.eventstream.AnalyzerFactory;
import edu.sjsu.cmpe202.eventstream.EventStreamAnalyzer;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;

/** Command-line entry point. */
public final class Main {

    public static final int EXIT_OK = 0;
    public static final int EXIT_USAGE = 2;
    public static final int EXIT_IO = 1;

    private Main() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    /** Runs the application and returns its exit code (testable without System.exit). */
    public static int run(String[] args, PrintStream out, PrintStream err) {
        CliOptions options;
        try {
            options = CliOptions.parse(args);
        } catch (CliException e) {
            err.println("Error: " + e.getMessage());
            return EXIT_USAGE;
        }
        EventStreamAnalyzer analyzer = AnalyzerFactory.createDefault();
        try {
            analyzer.processFile(options.inputFile());
            List<Path> written = analyzer.writeResults(options.outDir());
            out.printf("Processed %d lines: %d classified, %d skipped.%n",
                    analyzer.linesRead(), analyzer.linesClassified(), analyzer.linesSkipped());
            for (Path p : written) {
                out.println("Wrote " + p);
            }
            return EXIT_OK;
        } catch (IOException e) {
            err.println("Error: " + e.getMessage());
            return EXIT_IO;
        }
    }
}
