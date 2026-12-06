import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.List;

/** Runs without JUnit or -ea: every check always executes. */
public final class TaskCliTest {
    private static int cases;

    private record Session(String output, String errors) { }

    public static void main(String[] args) throws Exception {
        createAndCompleteSession();
        invalidInputDoesNotConsumeId();
        invalidCommandsDoNotMutate();
        snapshotsAreDetached();
        unicodeLengthAndBlankBoundaries();
        missingIdAndRepeatedComplete();
        capacityDoesNotLoseExistingTasks();
        eofAndQuitAreDifferentBoundaries();
        independentSessionsHaveIndependentState();
        directRecordValidation();
        System.out.println("PASS " + cases + " behavioral scenarios");
    }

    private static void createAndCompleteSession() throws Exception {
        TaskList store = new TaskList();
        Session result = run(store, "list\ncreate  阅读 Java 文档  \ncreate write tests\ncomplete 1\nlist\nquit\n");
        equal(result.output(), "EMPTY\nCREATED 1\nCREATED 2\nCOMPLETED 1\n1\tDONE\t阅读 Java 文档\n2\tOPEN\twrite tests\nBYE\n");
        equal(result.errors(), "");
        equal(store.list().size(), 2);
        cases++;
    }

    private static void invalidInputDoesNotConsumeId() throws Exception {
        TaskList store = new TaskList();
        Session result = run(store, "create\ncreate " + "x".repeat(81) + "\ncreate A\ncreate B\n");
        equal(result.output(), "CREATED 1\nCREATED 2\n");
        equal(result.errors(), "ERROR title is required\nERROR title is longer than 80 code points\n");
        equal(store.list(), List.of(new TaskList.Task(1, "A", false), new TaskList.Task(2, "B", false)));
        cases++;
    }

    private static void invalidCommandsDoNotMutate() throws Exception {
        TaskList store = new TaskList();
        store.create("keep");
        List<TaskList.Task> before = store.list();
        Session result = run(store, "complete 0\ncomplete -1\ncomplete +1\ncomplete 01\ncomplete 2147483648\ncomplete 1 extra\ncomplete\nlist extra\nquit extra\nCREATE another\n");
        equal(result.output(), "");
        equal(result.errors().lines().count(), 10L);
        equal(store.list(), before);
        cases++;
    }

    private static void snapshotsAreDetached() {
        TaskList store = new TaskList();
        store.create("A");
        List<TaskList.Task> snapshot = store.list();
        try {
            snapshot.clear();
            throw new AssertionError("snapshot must reject mutation");
        } catch (UnsupportedOperationException expected) {
            equal(store.list().size(), 1);
        }
        store.complete(1);
        store.create("B");
        equal(snapshot, List.of(new TaskList.Task(1, "A", false)));
        equal(store.list().getFirst().done(), true);
        cases++;
    }

    private static void unicodeLengthAndBlankBoundaries() {
        TaskList store = new TaskList();
        equal(store.create("😀".repeat(80)).title().codePointCount(0, 160), 80);
        List<TaskList.Task> before = store.list();
        rejects(() -> store.create("😀".repeat(81)));
        rejects(() -> store.create(null));
        rejects(() -> store.create("\u2003\u2003"));
        rejects(() -> store.create("\u00a0"));
        rejects(() -> store.create("A\tB"));
        rejects(() -> store.create("A\u0000B"));
        equal(store.list(), before);
        equal(store.create("B").id(), 2);
        cases++;
    }

    private static void missingIdAndRepeatedComplete() {
        TaskList store = new TaskList();
        store.create("A");
        List<TaskList.Task> before = store.list();
        rejects(() -> store.complete(2));
        rejects(() -> store.complete(-1));
        equal(store.list(), before);
        equal(store.complete(1), store.complete(1));
        equal(store.list(), List.of(new TaskList.Task(1, "A", true)));
        cases++;
    }

    private static void capacityDoesNotLoseExistingTasks() {
        TaskList store = new TaskList();
        for (int i = 1; i <= 100; i++) {
            equal(store.create("task " + i).id(), i);
        }
        List<TaskList.Task> before = store.list();
        rejects(() -> store.create("overflow"));
        equal(store.list(), before);
        store.complete(100);
        equal(store.list().getLast(), new TaskList.Task(100, "task 100", true));
        equal(store.list().size(), 100);
        cases++;
    }

    private static void eofAndQuitAreDifferentBoundaries() throws Exception {
        TaskList store = new TaskList();
        equal(run(store, "\n  \ncreate one").output(), "CREATED 1\n");
        Session quit = run(store, "help\nquit\ncreate ignored\n");
        equal(quit.output(), "create <title> | list | complete <positive-id> | help | quit\nBYE\n");
        equal(quit.errors(), "");
        equal(store.list().size(), 1);
        rejectsOutputFailure("help\n");  // EOF must surface the failed write.
        rejectsOutputFailure("quit\n");  // Explicit quit must use the same check.
        TaskList partial = rejectsOutputFailure("create A\ncreate B\n");
        equal(partial.list(), List.of(new TaskList.Task(1, "A", false)));
        cases++;
    }

    private static void independentSessionsHaveIndependentState() throws Exception {
        equal(run(new TaskList(), "create A\n").output(), "CREATED 1\n");
        equal(run(new TaskList(), "list\n").output(), "EMPTY\n");
        cases++;
    }

    private static void directRecordValidation() {
        rejects(() -> new TaskList.Task(0, "A", false));
        rejects(() -> new TaskList.Task(1, " ", false));
        equal(new TaskList.Task(1, " A ", false).title(), "A");
        cases++;
    }

    private static Session run(TaskList store, String input) throws Exception {
        StringWriter output = new StringWriter();
        StringWriter errors = new StringWriter();
        TaskCli.run(store, new StringReader(input), output, errors);
        return new Session(output.toString().replace("\r\n", "\n"), errors.toString().replace("\r\n", "\n"));
    }

    private static void rejects(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("expected input rejection");
    }

    private static TaskList rejectsOutputFailure(String input) throws Exception {
        TaskList store = new TaskList();
        Writer broken = new Writer() {
            @Override
            public void write(char[] buffer, int offset, int length) throws IOException {
                throw new IOException("simulated output failure");
            }

            @Override
            public void flush() { }

            @Override
            public void close() { }
        };
        try {
            TaskCli.run(store, new StringReader(input), broken, new StringWriter());
        } catch (IOException expected) {
            return store;
        }
        throw new AssertionError("expected output IOException for " + input.strip());
    }

    private static void equal(Object actual, Object expected) {
        if (!java.util.Objects.equals(actual, expected)) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }
}
