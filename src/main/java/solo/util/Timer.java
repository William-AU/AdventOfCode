package solo.util;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class Timer {
    private static final int BASE_ITERATIONS = 100;

    public interface TimeableFunction {
        void run();
    }

    public record TimingResult(int numberOfRuns, double averageDurationMs, double minDurationMs, double maxDurationMs,
                               String name) {
        @Override
        public String toString() {
            return name + "\n"
                    + "Number of runs: " + numberOfRuns + "\n"
                    + "Average duration: " + averageDurationMs + "ms, (min " + minDurationMs + "ms, max " + maxDurationMs + "ms)";
        }
    }

    public static TimingResult time(TimeableFunction toTime, String iterationName) {
        List<Duration> runs = new ArrayList<>();
        Duration totalDuration = Duration.ZERO;
        Duration min = null;
        Duration max = null;
        for (int i = 0; i < BASE_ITERATIONS; i++) {
            long startTime = System.nanoTime();
            toTime.run();
            long endTime = System.nanoTime();
            Duration duration = Duration.ofNanos(endTime - startTime);
            runs.add(duration);
            if (min == null || duration.compareTo(min) < 0) {
                min = duration;
            }
            if (max == null || duration.compareTo(max) > 0) {
                max = duration;
            }
            totalDuration.plus(duration);
            System.out.println("Timed method took: " + duration.toNanos() + "ns");
        }

        return new TimingResult(
                BASE_ITERATIONS,
                calculateAverage(runs),
                min.toNanos() / 1_000_000.0,
                max.toNanos() / 1_000_000.0,
                iterationName
        );
    }

    private static double calculateAverage(List<Duration> runs) {
        // Using Duration.divide internally converts to millis and rounds to 0 (likely since longs are too small) so we have to do the calculation manually
        double totalTimeMs = 0.0;
        for (Duration run : runs) {
            totalTimeMs += run.toNanos() / 1_000_000.0;
            System.out.println("Run took: " + run.toNanos() / 1_000_000.0 + "ms");
        }
        System.out.println("TotalTimeMs: " + totalTimeMs);
        return totalTimeMs / BASE_ITERATIONS;
    }
}
