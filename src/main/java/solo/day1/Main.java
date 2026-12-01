package solo.day1;

import solo.util.InputReader;
import solo.util.OutputWriter;
import solo.util.Timer;

import java.util.*;

public class Main {
    public static void main() {
        List<Integer> ids = InputReader.readIntList("day1");
        Timer.TimingResult time = Timer.time(() -> findMostCommonIdNaive(new ArrayList<>(ids)), "Naïve");
        System.out.println("___SOLUTION___");
        System.out.println(findMostCommonIdNaive(ids));
        System.out.println("______________");
        OutputWriter.writeTimingResults("day1", Collections.singletonList(time));
    }

    private static int findMostCommonIdNaive(List<Integer> ids) {
        Map<Integer, Integer> results = new HashMap<>();
        for (Integer id : ids) {
            if (results.containsKey(id)) {
                results.put(id, results.get(id) + 1);
            } else {
                results.put(id, 1);
            }
        }
        int result = 0;
        for (int i = 0; i < 3; i++) {
            Map.Entry<Integer, Integer> maxEntry = findMaxEntry(results);
            result = result == 0 ? maxEntry.getKey() : result * maxEntry.getKey();
            results.remove(maxEntry.getKey());
        }
        return result;
    }

    private static Map.Entry<Integer, Integer> findMaxEntry(Map<Integer, Integer> map) {
        Map.Entry<Integer, Integer> maxEntry = null;
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (maxEntry == null || entry.getValue() > maxEntry.getValue()) {
                maxEntry = entry;
            }
        }
        return maxEntry;
    }
}
