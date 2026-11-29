package edu.sjsu.cmpe202.eventstream.stats;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatisticsTest {

    @Test
    void medianOfOddCountIsMiddleValue() {
        assertEquals(3.0, Statistics.median(new double[]{5, 1, 3}));
    }

    @Test
    void medianOfEvenCountAveragesTwoMiddleValues() {
        assertEquals(2.5, Statistics.median(new double[]{4, 1, 3, 2}));
    }

    @Test
    void populationStdDevDividesByN() {
        // {2,4,4,4,5,5,7,9}: mean 5, population variance 4 -> std dev 2 (sample would be ~2.14)
        assertEquals(2.0, Statistics.populationStdDev(new double[]{2, 4, 4, 4, 5, 5, 7, 9}), 1e-12);
        assertEquals(0.0, Statistics.populationStdDev(new double[]{7}));
    }

    @Test
    void nearestRankPercentileUsesCeilIndex() {
        List<Long> sorted = List.of(10L, 20L, 30L, 40L); // N = 4
        assertEquals(20L, Statistics.nearestRankPercentile(sorted, 50)); // ceil(2.0)-1 = 1
        assertEquals(40L, Statistics.nearestRankPercentile(sorted, 90)); // ceil(3.6)-1 = 3
        assertEquals(40L, Statistics.nearestRankPercentile(sorted, 99));
        assertEquals(10L, Statistics.nearestRankPercentile(sorted, 1));  // ceil(0.04)-1 = 0
    }

    @Test
    void percentile50CanDifferFromMedianForEvenN() {
        double median = Statistics.median(new double[]{10, 20, 30, 40});
        long p50 = Statistics.nearestRankPercentile(List.of(10L, 20L, 30L, 40L), 50);
        assertEquals(25.0, median);
        assertEquals(20L, p50);
    }

    @Test
    void roundsToOneDecimalAndDropsPointForWholeNumbers() {
        assertEquals(21.3, Statistics.roundToOneDecimal(21.25));      // half up
        assertEquals(2.7, Statistics.roundToOneDecimal(2.6575));
        assertEquals(40L, Statistics.roundToOneDecimal(40.0));       // integer, no ".0"
        assertEquals(45L, Statistics.roundToOneDecimal(44.96));      // rounds to a whole number
        assertEquals(-1.5, Statistics.roundToOneDecimal(-1.46));
    }

    @Test
    void emptyInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Statistics.mean(new double[0]));
        assertThrows(IllegalArgumentException.class, () -> Statistics.nearestRankPercentile(List.of(), 50));
    }
}
