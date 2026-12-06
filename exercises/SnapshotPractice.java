import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SnapshotPractice {
    private SnapshotPractice() { }

    public static void main(String[] args) {
        TaskList tasks = new TaskList();
        tasks.create("A");
        List<TaskList.Task> snapshot = tasks.list();
        tasks.complete(1);
        tasks.create("B");
        System.out.println("snapshot=" + snapshot);
        System.out.println("current=" + tasks.list());
        try {
            snapshot.clear();
        } catch (UnsupportedOperationException expected) {
            System.out.println("snapshot cannot be modified");
        }
        System.out.println("current size=" + tasks.list().size());

        List<String> original = new ArrayList<>();
        original.add("A");
        List<String> view = Collections.unmodifiableList(original);
        List<String> copy = List.copyOf(original);
        original.add("B");
        System.out.println("view=" + view);
        System.out.println("copy=" + copy);
    }
}
