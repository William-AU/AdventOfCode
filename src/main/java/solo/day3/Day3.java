package solo.day3;

import solo.util.InputReader;
import solo.util.OutputWriter;
import solo.util.Timer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day3 {
    static void main() {
        List<String> rawInput = InputReader.readAsStringList("day3");
        // Solution only supports perfectly square worlds (relatively simple to expand it to arbitrary world sizes but not needed in the puzzle)
        assert rawInput.size() == rawInput.get(0).length();

        Timer.TimingResult time1 = Timer.time(() -> countSquaresNaive(rawInput, false), "Naive (Part 1)");
        System.out.println("___PART 1___");
        System.out.println(countSquaresNaive(rawInput, false));
        System.out.println("_____________");

        Timer.TimingResult time2 = Timer.time(() -> countSquaresNaive(rawInput, true), "Naive (Part 2)");
        System.out.println("___PART 2___");
        System.out.println(countSquaresNaive(rawInput, true));
        System.out.println("_____________");



        OutputWriter.writeTimingResults("day3", new ArrayList<>() {{
            add(time1);
            add(time2);
        }});

    }

    // (0,0) -> Top left corner
    // x, left -> right
    // y, up -> down
    private record Point(int x, int y) {
        public Point {
            if (x < 0) {
                throw new IllegalArgumentException("Point.X cannot be negative");
            }
            if (y < 0) {
                throw new IllegalArgumentException("Point.Y cannot be negative");
            }
        }

        public Point add(int addX, int addY) {
            return new Point(x + addX, y + addY);
        }
    }

    private static class Edge {
        private int length;
        private int trees;

        public Edge(int length) {
            this.length = length;
        }

        public int getTrees() {
            return trees;
        }

        public void setTrees(int trees) {
            this.trees = trees;
        }
    }

    private record Square(Point topLeft, Point topRight, Point bottomLeft, Point bottomRight) {
        public Square rotate() {
            return new Square(
                    topLeft.add(1, 0),
                    topRight.add(0, 1),
                    bottomLeft.add(0, -1),
                    bottomRight.add(-1, 0));
        }

        public int size() {
            return topRight.x - topLeft.x;
        }
    }

    private static Map<Point, Boolean> toMap(List<String> rawInput) {
        Map<Point, Boolean> result = new HashMap<>();
        int x = 0;
        int y = 0;
        for (String line : rawInput) {
            x = 0;
            for (char c : line.toCharArray()) {
                assert c == '.' || c == '#';
                boolean treeExists = c == '#';
                result.put(new Point(x, y), treeExists);
                x++;
            }
            y++;
        }
        return result;
    }

    private static boolean checkWindow(Map<Point, Boolean> treeMap, Square square) {
        // Simply check the 4 corners of the window
        // Note that we specifically want to fail hard if a point doesn't exist, since it is the responsibility of the
        // caller to ensure the window is sensible
        if (!treeMap.get(square.topLeft())) return false;
        if (!treeMap.get(square.topRight())) return false;
        if (!treeMap.get(square.bottomLeft())) return false;
        if (!treeMap.get(square.bottomRight())) return false;
        return true;
    }


    private static int countWindowRotated(Map<Point, Boolean> treeMap, Square square) {
        // The basic approach is to simply check each possible rotation, since a "rotation" always moves all points one
        // distance, there are exactly WIDTH - 1 number of rotations (but we check the 0th rotation, hence no -1)
        int numberOfRotations = square.size();
        int count = 0;
        Square rotatedSquare = square;
        for (int i = 0; i < numberOfRotations; i++) {
            if (checkWindow(treeMap, rotatedSquare)) {
                count++;
            }
            rotatedSquare = rotatedSquare.rotate();
        }
        return count;
    }

    private static int countSquaresWithWindowSize(Map<Point, Boolean> treeMap, int windowSize, int maxWidth, boolean allowRotated) {
        // Note: Assumes square world, if not, replace with maxX and maxY
        int allowedIterations = maxWidth - windowSize;
        int count = 0;
        for (int y = 0; y < allowedIterations; y++) {
            for (int x = 0; x < allowedIterations; x++) {
                Square square = new Square(
                        new Point(x, y),
                        new Point(x + windowSize, y),
                        new Point(x, y + windowSize),
                        new Point(x + windowSize, y + windowSize)
                );
                if (allowRotated) {
                    count += countWindowRotated(treeMap, square);
                } else {

                    if (checkWindow(treeMap, square)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }


    private static int countSquaresNaive(List<String> input, boolean allowRotated) {
        int totalWidth = input.size();
        // No squares can exist with window size < 2
        int windowSize = 2;
        Map<Point, Boolean> treeMap = toMap(input);
        int totalSquares = 0;
        while (windowSize < totalWidth) {
            totalSquares += countSquaresWithWindowSize(treeMap, windowSize, totalWidth, allowRotated);
            windowSize++;
        }
        return totalSquares;
    }
}
