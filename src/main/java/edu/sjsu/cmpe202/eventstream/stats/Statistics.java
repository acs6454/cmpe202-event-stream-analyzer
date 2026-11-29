package edu.sjsu.cmpe202.eventstream.stats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

/** Pure statistical helpers. All methods reject empty input. */
public final class Statistics {

    private Statistics() {
    }

    public static double min(double[] values) {
        requireNonEmpty(values.length);
        return Arrays.stream(values).min().orElseThrow();
    }

    public static double max(double[] values) {
        requireNonEmpty(values.length);
        return Arrays.stream(values).max().orElseThrow();
    }

    public static double mean(double[] values) {
        requireNonEmpty(values.length);
        double sum = 0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.length;
    }

    /** Middle value; for an even count, the average of the two middle values. */
    public static double median(double[] values) {
        requireNonEmpty(values.length);
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        int mid = sorted.length / 2;
        return sorted.length % 2 == 1 ? sorted[mid] : (sorted[mid - 1] + sorted[mid]) / 2.0;
    }

    /** Population standard deviation (divides by N, not N-1). */
    public static double populationStdDev(double[] values) {
        double mean = mean(values);
        double sumSq = 0;
        for (double v : values) {
            double d = v - mean;
            sumSq += d * d;
        }
        return Math.sqrt(sumSq / values.length);
    }

    /**
     * Nearest-rank percentile: the value at 0-based index {@code ceil(p/100 * N) - 1} of the
     * sorted list. {@code p} must be in (0, 100].
     */
    public static long nearestRankPercentile(List<Long> sortedValues, double p) {
        requireNonEmpty(sortedValues.size());
        if (!(p > 0 && p <= 100)) {
            throw new IllegalArgumentException("percentile must be in (0, 100]: " + p);
        }
        int index = (int) Math.ceil(p / 100.0 * sortedValues.size()) - 1;
        return sortedValues.get(Math.max(0, index));
    }

    /**
     * Rounds to one decimal place (half up). Whole results come back as a {@link Long} so
     * they serialise without a decimal point ({@code 40}, not {@code 40.0}).
     */
    public static Number roundToOneDecimal(double value) {
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
        if (rounded.stripTrailingZeros().scale() <= 0) {
            return rounded.longValueExact();
        }
        return rounded.doubleValue();
    }

    private static void requireNonEmpty(int size) {
        if (size == 0) {
            throw new IllegalArgumentException("values must not be empty");
        }
    }
}
