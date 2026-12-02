package solo.util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class OutputWriter {
    public static void writeTimingResults(String fileName, List<Timer.TimingResult> times) {
        String path = "src/main/resources/output/" + fileName;
        StringBuilder content = new StringBuilder();
        String prefix = "";
        for (Timer.TimingResult time : times) {
            content.append(prefix);
            content.append(time.toString());
            prefix = "\n\n";
        }
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(path));
            writer.write(content.toString());
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
