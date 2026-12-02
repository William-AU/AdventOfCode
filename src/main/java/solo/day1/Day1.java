package solo.day1;

import solo.util.InputReader;
import solo.util.OutputWriter;
import solo.util.Timer;

import java.util.*;

public class Day1 {
    public static void main() {
        List<Integer> ids = InputReader.readIntList("day1");
        Timer.TimingResult time1 = Timer.time(() -> findMostCommonIdNaive(new ArrayList<>(ids)), "Naïve (Part 1)");
        System.out.println("___PART 1___");
        System.out.println(findMostCommonIdNaive(ids));
        System.out.println("_____________");

        Timer.TimingResult time2 = Timer.time(() -> findLeastCommonIdNaive(new ArrayList<>(ids)), "Naïve (Part 2)");
        System.out.println("___PART 2___");
        System.out.println(findLeastCommonIdNaive(ids));
        System.out.println("_____________");

        OutputWriter.writeTimingResults("day1", new ArrayList<>() {{
            add(time1);
            add(time2);
        }});
    }

    private static Map<Integer, Integer> extractOccuranceMap(List<Integer> ids) {
        Map<Integer, Integer> results = new HashMap<>();
        for (Integer id : ids) {
            if (results.containsKey(id)) {
                results.put(id, results.get(id) + 1);
            } else {
                results.put(id, 1);
            }
        }
        return results;
    }

    private static int findLeastCommonIdNaive(List<Integer> ids) {
        Map<Integer, Integer> results = extractOccuranceMap(ids);
        int result = 0;
        for (int i = 0; i < 3; i++) {
            Map.Entry<Integer, Integer> minEntry = findEntry(results, (existingValue, newValue) -> newValue < existingValue);
            result = result == 0 ? minEntry.getKey() : result * minEntry.getKey();
            results.remove(minEntry.getKey());
        }
        return result;
    }

    private static int findMostCommonIdNaive(List<Integer> ids) {
        Map<Integer, Integer> results = extractOccuranceMap(ids);
        int result = 0;
        for (int i = 0; i < 3; i++) {
            Map.Entry<Integer, Integer> maxEntry = findEntry(results, (existingValue, newValue) -> newValue > existingValue);
            result = result == 0 ? maxEntry.getKey() : result * maxEntry.getKey();
            results.remove(maxEntry.getKey());
        }
        return result;
    }

    private static Map.Entry<Integer, Integer> findEntry(Map<Integer, Integer> map, Comparitor comparitor) {
        Map.Entry<Integer, Integer> existingEntry = null;
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (existingEntry == null || comparitor.compare(existingEntry.getValue(), entry.getValue())) {
                existingEntry = entry;
            }
        }
        return existingEntry;
    }

    private interface Comparitor {
        boolean compare(int existingValue, int newValue);
    }
}
