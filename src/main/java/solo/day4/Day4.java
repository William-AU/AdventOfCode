package solo.day4;

import solo.util.InputReader;
import solo.util.OutputWriter;
import solo.util.Timer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Day4 {
    static void main() {
        List<String> codes = InputReader.readAsStringList("day4");
        // Note: One might argue that this breaks the self-imposed rule of no precomputation, but in this case we
        // consider the "no newline input" to be a new puzzle input, as we can get this behaviour simply by changing how we read the file
        List<String> singleCodeString = Collections.singletonList(InputReader.readAsSingleString("day4"));

        Timer.TimingResult time1 = Timer.time(() -> findOptimalInstruction(codes), "Sliding Window (Part 1)");
        System.out.println("___PART 1___");
        System.out.println(findOptimalInstruction(codes));
        System.out.println("_____________");

        Timer.TimingResult time2 = Timer.time(() -> findOptimalInstruction(singleCodeString), "Sliding Window (Part 2)");
        System.out.println("___PART 2___");
        System.out.println(findOptimalInstruction(singleCodeString));
        System.out.println("_____________");



        OutputWriter.writeTimingResults("day4", new ArrayList<>() {{
            add(time1);
            add(time2);
        }});
    }
    private static int findOptimalInstruction(List<String> codes) {
        int totalCost = 0;
        for (String code : codes) {
            totalCost += calculateCostForSingleInstruction(code);
        }
        return totalCost;
    }

    private static int calculateCostForSingleInstruction(String instruction) {
        // Note: Start with window size 1, as window size 0 does not make sense (division by 0)
        for (int i = 1; i < instruction.length(); i++) {
            // Note that the string produced here can include the wildcard 'x' character, but we don't need to account for this as we only need the string length.
            // The 'real' output could simply replace all these wildcards with any valid char like 'r' and it would be valid.
            String potentialSolution = checkWindow(instruction, i);
            if (potentialSolution != null) {
                return potentialSolution.length();
            }
        }
        // If we could not find a smaller instruction, then the answer is simply the full input
        return instruction.length();
    }

    /*
    The basic approach is to use a sliding window of potential solutions (initially entirely wildcards), then recursively
    updating the best solution by populating the wild cards with actual 'colours' until the entire window passes the string without error
    At that point, we know that we have found the minimum repeating string.

    Note the small caveat that we cannot accept a solution before we do a final scan of the solution to verify it is correct.
    This is required because updating the solution mid-scan could invalidate the checks made before the wildcard replacement.
     */
    private static String checkWindow(String instruction, int windowSize) {
        int steps = instruction.length() / windowSize;
        if (instruction.length() % windowSize != 0) {
            steps++;
        }
        String initialSolution = "x".repeat(windowSize);
        return scanInstruction(instruction, windowSize, steps, initialSolution);
    }

    private static String scanInstruction(String instruction, int windowSize, int steps, String solution) {
        char[] newSolution = solution.toCharArray();
        for (int step = 0; step < steps; step++) {
            String substring = extractSubstring(instruction, windowSize, step);
            // Note that substring.length might not equal window size, it only holds that substring.length <= windowSize
            for (int i = 0; i < substring.length(); i++) {
                char instructionChar = substring.charAt(i);
                char newSolutionChar = newSolution[i];
                // Case 1: If the solution char and instruction char match, the substring correctly models this part of the instruction
                if (instructionChar == newSolutionChar) {
                    continue;
                }
                // Case 2: If the instruction is a wildcard, we always pass, no matter the solution we have chosen
                if (instructionChar == '?') {
                    continue;
                }
                // Case 3: If we have a mismatch but the solution still has a wildcard, we can replace the wildcard with the actual instruction
                if (newSolutionChar == 'x') {
                    newSolution[i] = instructionChar;
                    continue;
                }
                // Case 4: We have a mismatch and we have no wildcard left to replace, thus our solution must not be possible and we can exit early
                return null;
            }
        }
        // If the solution passes without having to replace anything, then the new solution is guaranteed to be correct
        String newSolutionString = new String(newSolution);
        if (solution.equals(newSolutionString)) {
            return solution;
        }
        // Otherwise, we have to ensure that replacing a wildcard didn't invalidate the solution for the instruction before the replacement
        return scanInstruction(instruction, windowSize, steps, newSolutionString);
    }

    private static String extractSubstring(String instruction, int windowSize, int step) {
        if ((step + 1) * windowSize > instruction.length()) {
            return instruction.substring(step * windowSize);
        }
        return instruction.substring(step * windowSize, (step + 1) * windowSize);
    }
}
