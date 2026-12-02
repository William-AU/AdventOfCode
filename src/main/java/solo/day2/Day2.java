package solo.day2;

import solo.util.InputReader;
import solo.util.OutputWriter;
import solo.util.Timer;

import java.util.*;

public class Day2 {
    static void main() {
        String instructions = InputReader.readAsSingleString("day2");
        Timer.TimingResult time1 = Timer.time(() -> partOne(instructions), "Modulo (Part 1)");
        System.out.println("___PART 1___");
        System.out.println(partOne(instructions));
        System.out.println("_____________");

        Timer.TimingResult time2 = Timer.time(() -> partTwo(instructions), "Simple Count (Part 2)");
        System.out.println("___PART 2___");
        System.out.println(partTwo(instructions));
        System.out.println("_____________");

        OutputWriter.writeTimingResults("day2", new ArrayList<>() {{
            add(time1);
            add(time2);
        }});
    }

    private static int partOne(String instructions) {
        // The problem can be modelled by assigning each signal color a number (order given by the puzzle), then
        // calculating the distance travelled as (signal_to_move_to - current_signal) % 6, with the only extra mapping:
        // 0 -> 6, since moving to the "same" signal is actually moving to the next signal
        return calculateDistance(instructions);
    }

    private static int partTwo(String instructions) {
        // Part two is "simply" implementing the greedy algorithm given

        // The only thing that actually matters here is the number of occurrences of each instruction, as the algorithm
        // always greedily fills in "blocks" of signals
        Map<Character, Integer> countMap = new HashMap<>();
        // While iterating the instructions, we take this opportunity to maintain a set of known instructions (useful later)
        Set<Character> instructionSet = new HashSet<>();
        for (char c : instructions.toCharArray()) {
            if (countMap.containsKey(c)) {
                countMap.put(c, countMap.get(c) + 1);
            } else {
                countMap.put(c, 1);
            }
            instructionSet.add(c);
        }
        char position = 'r';
        // We keep a running total of the distance instead of building up the actual output instruction list for performance
        // This is only possible because the puzzle answer only requires the distance, and not the actual rearranged instructions
        int distance = 0;
        while (!instructionSet.isEmpty()) {
            // Case 0a: Ensure instruction set is updated if position hits 0
            if (instructionSet.contains(position) && countMap.get(position) == 0) {
                instructionSet.remove(position);
                continue;
            }
            // Case 1: If we can move to our own position, then that will always be the furthest we can move
            if (instructionSet.contains(position)) {
                int amount = countMap.get(position);
                // Moving to the same position is always distance 6
                distance += amount * 6;
                instructionSet.remove(position);
                // There is no need to update the count map since the instruction is removed from the set
                continue;
            }
            // Case 2: We can no longer move to our own position, find the next best position
            int nextBestInstruction = -1;
            int intPosition = mapToInt(position);
            // General idea: Move back one signal until we find one that exists, skip i=0 because we know that this instruction will never exist
            for (int i = 1; i < 6; i++) {
                if (intPosition - i == 0) {
                    nextBestInstruction = 6;
                } else {
                    // same modulo trick as part 1
                    nextBestInstruction = ((intPosition - i) % 6 + 6) % 6;
                }
                if (instructionSet.contains(mapToChar(nextBestInstruction))) {
                    break;
                }
            }
            char newPosition = mapToChar(nextBestInstruction);
            // Special case if there is exactly one of an instruction, otherwise the position will get removed after the next iteration
            if (countMap.get(newPosition) == 1) {
                instructionSet.remove(newPosition);
            }
            distance += calculateDistanceForSingleInstruction(intPosition, nextBestInstruction);
            // Update position
            position = newPosition;
            // Make sure that the count map is deduced correctly
            countMap.put(newPosition, countMap.get(newPosition) - 1);
        }
        return distance;
    }

    private static char mapToChar(int instruction) {
        return switch (instruction) {
            case 1 -> 'r';
            case 2 -> 'o';
            case 3 -> 'y';
            case 4 -> 'g';
            case 5 -> 'b';
            case 6 -> 'v';
            default -> throw new IllegalArgumentException("Unknown instruction: " + instruction);
        };
    }

    private static int mapToInt(char instruction) {
        return switch (instruction) {
            case 'r' -> 1;
            case 'o' -> 2;
            case 'y' -> 3;
            case 'g' -> 4;
            case 'b' -> 5;
            case 'v' -> 6;
            default -> throw new IllegalArgumentException("Unknown instruction: " + instruction);
        };
    }

    private static int calculateDistanceForSingleInstruction(int position, int instruction) {
        int moved = instruction - position;
        if (moved == 0) return 6;
        // Java '%' is only a remainder function, and so we need to manually account for negative numbers.
        // The solution is the redundant addition below
        return (moved % 6 + 6) % 6;
    }

    private static int calculateDistance(String instructions) {
        int distance = 0;
        int position = mapToInt('r');
        for (char c : instructions.toCharArray()) {
            int intRpr = mapToInt(c);
            distance += calculateDistanceForSingleInstruction(position, intRpr);
            position = intRpr;
        }
        return distance;
    }


}
