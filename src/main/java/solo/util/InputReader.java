package solo.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InputReader {
    private static final String basePath = "src/main/resources/input/";

    public static List<String> readAsStringList(String fileName) {
        String path = basePath + fileName;
        File toRead = new File(path);
        List<String> result = new ArrayList<>();
        try (Scanner reader = new Scanner(toRead)) {
            while (reader.hasNextLine()) {
                String line = reader.nextLine().replace("\n", "");
                if (!line.isBlank()) {
                    result.add(line);
                }
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("Failed to read file");
            e.printStackTrace();
        }
        return result;
    }

    public static String readAsSingleString(String fileName) {
        String path = basePath + fileName;
        File toRead = new File(path);
        StringBuilder result = new StringBuilder();
        try (Scanner reader = new Scanner(toRead)) {
            while (reader.hasNextLine()) {
                String line = reader.nextLine().replace("\n", "");
                if (!line.isBlank()) {
                    result.append(line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Failed to read file");
            e.printStackTrace();
        }

        return result.toString();
    }

    public static List<Integer> readIntList(String fileName) {
        String path = basePath + fileName;
        File toRead = new File(path);
        List<Integer> result = new ArrayList<>();
        try (Scanner reader = new Scanner(toRead)) {
            while (reader.hasNextLine()) {
                String data = reader.nextLine();
                Integer parsed = Integer.parseInt(data);
                result.add(parsed);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Failed to read file");
            e.printStackTrace();
        }
        return result;
    }

}
