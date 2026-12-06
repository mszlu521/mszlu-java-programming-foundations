import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

/** Reference scenarios for the pending extension taught in the final lesson. */
public final class PendingTest {
    public static void main(String[] args) throws Exception {
        modelSnapshot();
        cliProtocol();
        System.out.println("PASS 2 pending scenarios");
    }

    private static void modelSnapshot() {
        TaskList store = new TaskList();
        equal(store.pending(), List.of());
        store.create("A");
        store.create("B");
        store.create("C");
        store.complete(2);
        var before = store.list();
        var snapshot = store.pending();
        equal(snapshot.stream().map(TaskList.Task::id).toList(), List.of(1, 3));
        equal(store.list(), before);
        try {
            snapshot.clear();
            throw new AssertionError("pending must return an unmodifiable snapshot");
        } catch (UnsupportedOperationException expected) {
            equal(store.list(), before);
        }
        store.complete(1);
        equal(snapshot, List.of(new TaskList.Task(1, "A", false), new TaskList.Task(3, "C", false)));
        store.complete(3);
        equal(store.pending(), List.of());
    }

    private static void cliProtocol() throws Exception {
        TaskList store = new TaskList();
        StringWriter out = new StringWriter();
        StringWriter err = new StringWriter();
        TaskCli.run(store, new StringReader(
                "pending\ncreate A\ncreate B\ncomplete 1\npending\npending extra\nlist\nhelp\nquit\n"), out, err);
        equal(out.toString().replace("\r\n", "\n"),
                "EMPTY\nCREATED 1\nCREATED 2\nCOMPLETED 1\n2\tOPEN\tB\n1\tDONE\tA\n2\tOPEN\tB\n"
                + "create <title> | list | pending | complete <positive-id> | help | quit\nBYE\n");
        equal(err.toString().replace("\r\n", "\n"), "ERROR command takes no argument\n");
        equal(store.list(), List.of(new TaskList.Task(1, "A", true), new TaskList.Task(2, "B", false)));
    }

    private static void equal(Object actual, Object expected) {
        if (!java.util.Objects.equals(actual, expected)) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }
}
