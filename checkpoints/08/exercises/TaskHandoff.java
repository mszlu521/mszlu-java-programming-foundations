import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;

/** Exports one in-memory CLI session as the next course's versioned input. */
public final class TaskHandoff {
    private TaskHandoff() { }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: java TaskHandoff <new-output-file>");
            System.exit(2);
        }

        TaskList tasks = new TaskList();
        TaskCli.run(tasks, new InputStreamReader(System.in, StandardCharsets.UTF_8),
                new OutputStreamWriter(System.out, StandardCharsets.UTF_8),
                new OutputStreamWriter(System.err, StandardCharsets.UTF_8));
        Path output = Path.of(args[0]).toAbsolutePath().normalize();
        writeNew(output, tasks.list());
        System.out.println("EXPORTED " + output);
    }

    static void writeNew(Path output, List<TaskList.Task> tasks) throws java.io.IOException {
        Files.writeString(output, toJson(tasks), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
    }

    static String toJson(List<TaskList.Task> tasks) {
        StringBuilder json = new StringBuilder();
        json.append("{\"schemaVersion\":1,")
                .append("\"producer\":{\"course\":\"java-task-foundations\",\"artifact\":\"study-task-list\",\"format\":\"json\"},")
                .append("\"consumer\":{\"course\":\"java-http-service-basics\",\"fixture\":\"src/test/resources/stage0-handoff.v1.json\"},")
                .append("\"taskContract\":{\"id\":\"positive unique integer\",\"titleMaxUnicodeCodePoints\":80,\"stateField\":\"done\",\"stateType\":\"boolean\"},")
                .append("\"tasks\":[");
        for (int i = 0; i < tasks.size(); i++) {
            TaskList.Task task = tasks.get(i);
            if (i > 0) {
                json.append(',');
            }
            json.append("{\"id\":").append(task.id())
                    .append(",\"title\":").append(quote(task.title()))
                    .append(",\"done\":").append(task.done()).append('}');
        }
        return json.append("]}").append(System.lineSeparator()).toString();
    }

    static String quote(String value) {
        StringBuilder json = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                case '\b' -> json.append("\\b");
                case '\f' -> json.append("\\f");
                case '\n' -> json.append("\\n");
                case '\r' -> json.append("\\r");
                case '\t' -> json.append("\\t");
                default -> {
                    if (character < 0x20 || Character.isSurrogate(character)) {
                        json.append(String.format(Locale.ROOT, "\\u%04x", (int) character));
                    } else {
                        json.append(character);
                    }
                }
            }
        }
        return json.append('"').toString();
    }
}
