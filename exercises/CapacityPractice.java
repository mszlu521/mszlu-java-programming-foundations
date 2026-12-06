import java.util.List;

public final class CapacityPractice {
    private CapacityPractice() { }

    public static void main(String[] args) {
        TaskList tasks = new TaskList();
        for (int i = 1; i <= TaskList.MAX_TASKS; i++) {
            TaskList.Task task = tasks.create("task " + i);
            if (task.id() != i) {
                throw new AssertionError("unexpected task ID " + task.id());
            }
        }

        List<TaskList.Task> before = tasks.list();
        try {
            tasks.create("overflow");
            throw new AssertionError("101st task was accepted");
        } catch (IllegalArgumentException expected) {
            System.out.println("101st task rejected: " + expected.getMessage());
        }
        if (!tasks.list().equals(before)) {
            throw new AssertionError("rejected create changed the task list");
        }

        TaskList.Task completed = tasks.complete(100);
        if (!completed.done() || tasks.list().size() != TaskList.MAX_TASKS) {
            throw new AssertionError("existing tasks stopped working at capacity");
        }
        System.out.println("existing task completed: " + completed.id());
        System.out.println("task count unchanged: " + tasks.list().size());
    }
}
