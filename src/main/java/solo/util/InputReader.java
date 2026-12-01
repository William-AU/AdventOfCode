package solo.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InputReader {
    public static List<Integer> readIntList(String fileName) {
        String path = "src/main/resources/input/" + fileName;
        File toRead = new File(path);
        System.out.println("Working Directory = " + System.getProperty("user.dir"));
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
