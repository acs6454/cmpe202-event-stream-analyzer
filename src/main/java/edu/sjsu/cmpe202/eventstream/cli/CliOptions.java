package edu.sjsu.cmpe202.eventstream.cli;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Parsed and validated command-line options. */
public record CliOptions(Path inputFile, Path outDir) {

    public static final String USAGE =
            "Usage: java -jar Arthi_ChandraSekar_EventStreamAnalyzer.jar --file <events.txt> [--outdir <directory>]";

    /** Parses {@code --file <path>} (required) and {@code --outdir <dir>} (default: "."). */
    public static CliOptions parse(String[] args) throws CliException {
        String file = null;
        String outDir = null;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--file" -> file = requireValue(args, ++i, arg);
                case "--outdir" -> outDir = requireValue(args, ++i, arg);
                case "-h", "--help" -> throw new CliException(USAGE);
                default -> throw new CliException("Unknown argument: " + arg + "\n" + USAGE);
            }
        }
        if (file == null) {
            throw new CliException("Missing required argument --file\n" + USAGE);
        }
        Path input = Paths.get(file);
        if (!Files.exists(input)) {
            throw new CliException("Input file not found: " + input);
        }
        if (!Files.isRegularFile(input) || !Files.isReadable(input)) {
            throw new CliException("Input path is not a readable file: " + input);
        }
        Path out = Paths.get(outDir == null ? "." : outDir);
        if (Files.exists(out) && !Files.isDirectory(out)) {
            throw new CliException("Output path exists and is not a directory: " + out);
        }
        return new CliOptions(input, out);
    }

    private static String requireValue(String[] args, int index, String flag) throws CliException {
        if (index >= args.length || args[index].startsWith("--")) {
            throw new CliException("Missing value for " + flag + "\n" + USAGE);
        }
        return args[index];
    }
}
