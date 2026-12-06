import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

public class TaskSessionTest {
    public static void main(String[] args) throws Exception {
        TaskList store = new TaskList();
        StringWriter output = new StringWriter();
        StringWriter errors = new StringWriter();
        String commands = "create 阅读 Java 文档\ncomplete 01\ncomplete 1\nlist\nquit\n";
        TaskCli.run(store, new StringReader(commands), output, errors);

        equal(output.toString().replace("\r\n", "\n"),
                "CREATED 1\nCOMPLETED 1\n1\tDONE\t阅读 Java 文档\nBYE\n");
        equal(errors.toString().replace("\r\n", "\n"),
                "ERROR id must be positive decimal digits without leading zeroes\n");
        equal(store.list(), List.of(new TaskList.Task(1, "阅读 Java 文档", true)));
        System.out.println("PASS task session");
    }

    private static void equal(Object actual, Object expected) {
        if (!java.util.Objects.equals(actual, expected)) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }
}
