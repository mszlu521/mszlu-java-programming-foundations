import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Checks the file contract without adding a JSON-library dependency to the foundation course. */
public final class TaskHandoffTest {
    private TaskHandoffTest() { }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("java-task-handoff-");
        Path output = directory.resolve("stage0-handoff.v1.json");
        try {
            TaskList.Task task = new TaskList.Task(1, "quote \" slash \\ emoji 😀", true);
            String expected = "{\"schemaVersion\":1,\"producer\":{\"course\":\"java-task-foundations\",\"artifact\":\"study-task-list\",\"format\":\"json\"},"
                    + "\"consumer\":{\"course\":\"java-http-service-basics\",\"fixture\":\"src/test/resources/stage0-handoff.v1.json\"},"
                    + "\"taskContract\":{\"id\":\"positive unique integer\",\"titleMaxUnicodeCodePoints\":80,\"stateField\":\"done\",\"stateType\":\"boolean\"},"
                    + "\"tasks\":[{\"id\":1,\"title\":\"quote \\\" slash \\\\ emoji \\ud83d\\ude00\",\"done\":true}]}"
                    + System.lineSeparator();
            equal(TaskHandoff.quote("line\nnext"), "\"line\\nnext\"");
            equal(TaskHandoff.toJson(List.of(task)), expected);
            TaskHandoff.writeNew(output, List.of(task));
            equal(Files.readString(output), expected);
            try {
                TaskHandoff.writeNew(output, List.of(new TaskList.Task(1, "replace", false)));
                throw new AssertionError("existing handoff file must not be overwritten");
            } catch (java.nio.file.FileAlreadyExistsException expectedExists) {
                equal(Files.readString(output), expected);
            }
            System.out.println("PASS 2 handoff scenarios");
        } finally {
            Files.deleteIfExists(output);
            Files.deleteIfExists(directory);
        }
    }

    private static void equal(Object actual, Object expected) {
        if (!java.util.Objects.equals(actual, expected)) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }
}
