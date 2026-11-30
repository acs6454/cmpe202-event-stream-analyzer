# Event Stream Analyzer

A command-line tool that reads a plain-text file of IoT / smart-building event records, classifies each
line as a **Sensor Reading**, **Device Event** or **Access Record**, and writes aggregated results to
`sensors.json`, `devices.json` and `access.json`.

- Java 17+, Maven (wrapper included, so no Maven install is needed), Jackson for JSON, JUnit 5 for tests.
- The design document (problem statement, patterns, consequences, UML class diagram, extensibility) is in
  [`docs/Design.pdf`](docs/Design.pdf).

## Build

```bash
./mvnw clean package
```

This compiles the code, runs all JUnit tests, and produces a runnable fat jar at `target/Arthi_ChandraSekar_EventStreamAnalyzer.jar`. Its main class is
`edu.sjsu.cmpe202.eventstream.EventStreamAnalyzer`, which hands the arguments to the CLI code in `cli.Main`.

Run only the tests:

```bash
./mvnw test
```

## Run

```bash
java -jar target/Arthi_ChandraSekar_EventStreamAnalyzer.jar --file samples/events.txt --outdir results/
```

| Argument | Required | Description |
|---|---|---|
| `--file <filename.txt>` | yes | Path to the input file |
| `--outdir <directory>` | no | Output directory (default: current directory; created if missing) |

On success the tool prints a short summary, for example `Processed 14 lines: 12 classified, 2 skipped.`,
followed by the files it wrote. It always writes all three files, and writes `{}` when a type has no records.

**Errors:** a missing `--file`, a missing flag value, an unknown flag, or an input file that does not exist
or is not a regular file prints `Error: …` with usage to stderr and exits with code **2**. An I/O failure
while reading or writing exits with code **1**.

The sample input from the assignment is in `samples/events.txt`, and its output is in `samples/expected-output/`.

## Computation rules (for reproducible results)

| Rule | Implementation |
|---|---|
| **Percentiles** | **Nearest-rank method.** For a sorted list of N values, the p-th percentile is the value at 0-based index `ceil(p/100 * N) - 1`. Used for the 50th, 90th and 99th percentiles of `duration_ms`. |
| **Median** | Middle value for odd N; average of the two middle values for even N. It may therefore differ from the 50th percentile. |
| **Standard deviation** | Population standard deviation (divide by N). |
| **Rounding** | Decimal results are rounded half-up to 1 decimal place. A result that is a whole number is written without a decimal point (`45`, not `45.0`). |
| **most_frequent_severity** | The highest count wins. Ties go to the higher severity: CRITICAL > ERROR > WARN > INFO. |
| **flagged_users** | Users with 3 or more DENIED attempts **on that door**, sorted alphabetically. |
| **Zero counts** | When a type has data, `by_severity` lists all four severities and `results` lists both GRANTED and DENIED, including zero counts. |

## Parsing and classification rules

- A line is a sequence of space-separated `key=value` tokens. A value in double quotes may contain spaces
  (`msg="Heartbeat OK"`). Escaped quotes are not supported, as the assignment allows.
- A line is treated as corrupted and skipped silently in any of these cases: a token has no `=`, a key is
  empty, a quote is never closed, or text is glued to a closing quote.
- `ts` is parsed but not used. Extra keys are ignored. If a key repeats, the last value wins.
- **Sensor Reading**: a non-empty `sensor` and a numeric `reading`. Plain decimals, sign and exponent are
  allowed. `abc`, `NaN`, `Infinity`, hex and `1.5f` are rejected.
- **Device Event**: a non-empty `device` and a `severity` in {CRITICAL, ERROR, WARN, INFO}, matched
  case-sensitively.
- **Access Record**: non-empty `user` and `door`, a `result` in {GRANTED, DENIED}, and `duration_ms`
  as a non-negative integer.
- Lines are tested in the order Sensor → Device → Access, and the first match wins. A line that fails one
  type's validation can still match a later type.

## Design overview

```
Main ─► CliOptions                      (cli: argument parsing / validation)
  └──► AnalyzerFactory ─► EventStreamAnalyzer
                            ├─ LineParser            Strategy        (KeyValueLineParser)
                            ├─ RecordClassifier      Chain of Resp.  (Sensor → Device → Access)
                            ├─ List<Aggregator>      Strategy        (Sensor/DeviceEvent/Access)
                            └─ List<ResultWriter>    Strategy        (JsonResultWriter)
```

- **Chain of Responsibility + Template Method**: `RecordClassifier.classify()` is a final template that
  calls the `tryClassify()` hook and otherwise delegates to the next handler.
- **Strategy**: the parser, aggregators and writers are interfaces, so new input formats, record
  summaries and output formats are new classes. Several writers can run side by side.
- **Template Method**: `TypedAggregator<T>.add()` does the type check and cast once and calls `accept(T)`.
- **Factory**: `AnalyzerFactory` is the single place that wires the concrete classes together.

Parsing, classification, aggregation and output are separate packages. The analyzer contains no
`if/else` or `switch` on record type.

### Project layout

```
src/main/java/edu/sjsu/cmpe202/eventstream/
  cli/         Main, CliOptions, CliException
  parser/      LineParser, KeyValueLineParser
  classifier/  RecordClassifier (+ Sensor/DeviceEvent/AccessRecord classifiers), FieldValues
  model/       EventRecord, SensorReading, DeviceEvent, AccessRecord, Severity, AccessResult
  aggregator/  Aggregator, TypedAggregator, SensorAggregator, DeviceEventAggregator, AccessAggregator
  stats/       Statistics (median, population std dev, nearest-rank percentile, rounding)
  output/      ResultWriter, JsonResultWriter
  AnalyzerFactory, EventStreamAnalyzer
src/test/java/...  JUnit 5 tests (parser, classifiers, each aggregator, statistics, JSON output, CLI end-to-end)
docs/        Design.pdf, class-diagram.svg, class-diagram.puml, build/ (sources used to generate the PDF)
samples/     events.txt and expected-output/
```

## Tests

`./mvnw test` runs 63 JUnit 5 test cases in 8 test classes:

| Test class | Covers |
|---|---|
| `KeyValueLineParserTest` | key=value parsing, quoted values with spaces and `=`, whitespace, duplicates, corrupted lines |
| `RecordClassifierTest` | each record type, extra keys, fall-through, invalid numbers / enums / missing keys |
| `StatisticsTest` | odd and even median, population std dev, nearest-rank percentile, rounding, empty input |
| `SensorAggregatorTest` | all six per-sensor statistics, integer formatting, empty case |
| `DeviceEventAggregatorTest` | per-severity and per-device counts, tie-breaking, zero counts, empty case |
| `AccessAggregatorTest` | percentiles, GRANTED/DENIED, flagged users per door, single record, empty case |
| `JsonResultWriterTest` | 2-space pretty printing, `{}` for empty results |
| `MainTest` | end-to-end on the assignment sample, empty and garbage input, every CLI error path |

## Regenerating the design PDF (optional)

```bash
python3 docs/build/gen_diagram.py
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless --no-pdf-header-footer \
  --print-to-pdf=docs/Design.pdf docs/build/design.html
```
