import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

public final class TaskCli {
    private TaskCli() { }

    public static void main(String[] args) throws IOException {
        if (args.length != 0) {
            System.err.println("ERROR start without arguments; commands are read from stdin");
            System.exit(2);
        }
        run(new TaskList(), new InputStreamReader(System.in, StandardCharsets.UTF_8),
                new OutputStreamWriter(System.out, StandardCharsets.UTF_8),
                new OutputStreamWriter(System.err, StandardCharsets.UTF_8));
    }

    /** Does not close caller-owned streams. EOF ends the session without saving. */
    public static void run(TaskList store, Reader input, Writer output, Writer errors) throws IOException {
        BufferedReader reader = new BufferedReader(input);
        PrintWriter out = new PrintWriter(output, true);
        PrintWriter err = new PrintWriter(errors, true);
        String line;
        session: while ((line = reader.readLine()) != null) {
            String commandLine = line.strip();
            if (commandLine.isEmpty()) {
                continue;
            }
            String[] parts = commandLine.split("\\s+", 2);
            String argument = parts.length == 2 ? parts[1] : "";
            try {
                switch (parts[0]) {
                    case "create" -> out.println("CREATED " + store.create(argument).id());
                    case "list" -> {
                        noArgument(argument);
                        var tasks = store.list();
                        if (tasks.isEmpty()) {
                            out.println("EMPTY");
                        }
                        for (TaskList.Task task : tasks) {
                            out.println(task.id() + "\t" + (task.done() ? "DONE" : "OPEN") + "\t" + task.title());
                        }
                    }
                    case "complete" -> out.println("COMPLETED " + store.complete(parseId(argument)).id());
                    case "help" -> {
                        noArgument(argument);
                        out.println("create <title> | list | complete <positive-id> | help | quit");
                    }
                    case "quit" -> {
                        noArgument(argument);
                        out.println("BYE");
                        break session;
                    }
                    default -> throw new IllegalArgumentException("unknown command; use help");
                }
            } catch (IllegalArgumentException failure) {
                err.println("ERROR " + failure.getMessage());
            }
            checkOutput(out, err);
        }
        checkOutput(out, err);
    }

    private static void checkOutput(PrintWriter out, PrintWriter err) throws IOException {
        if (out.checkError() || err.checkError()) {
            throw new IOException("could not write session output");
        }
    }

    private static int parseId(String value) {
        if (!value.matches("[1-9][0-9]*")) {
            throw new IllegalArgumentException("id must be positive decimal digits without leading zeroes");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException failure) {
            throw new IllegalArgumentException("id is outside int range");
        }
    }

    private static void noArgument(String value) {
        if (!value.isEmpty()) {
            throw new IllegalArgumentException("command takes no argument");
        }
    }
}
