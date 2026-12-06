import java.util.List;

public class TaskApp {
    public static void main(String[] args) {
        TaskList store = new TaskList();
        store.create("阅读 Java 文档");
        List<TaskList.Task> before = store.list();
        store.complete(1);
        store.create("练习集合快照");
        System.out.println("before=" + before);
        System.out.println("current=" + store.list());
        try {
            before.clear();
            throw new AssertionError("快照不应被修改");
        } catch (UnsupportedOperationException error) {
            System.out.println("snapshot cannot be modified");
        }
    }
}
