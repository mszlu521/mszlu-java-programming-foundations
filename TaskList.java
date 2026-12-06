import java.util.ArrayList;
import java.util.List;

/** Single-process, in-memory teaching model; not thread safe. */
public final class TaskList {
    public static final int MAX_TASKS = 100;
    public static final int MAX_TITLE_CODE_POINTS = 80;

    public record Task(int id, String title, boolean done) {
        public Task {
            if (id < 1) {
                throw new IllegalArgumentException("id must be positive");
            }
            title = checkedTitle(title);
        }
    }

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public Task create(String title) {
        String checked = checkedTitle(title);
        if (tasks.size() >= MAX_TASKS) {
            throw new IllegalArgumentException("task limit reached (100)");
        }
        Task task = new Task(nextId, checked, false);
        tasks.add(task);
        nextId++;
        return task;
    }

    public List<Task> list() {
        return List.copyOf(tasks);
    }

    public Task complete(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("id must be positive");
        }
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            if (task.id() == id) {
                Task completed = new Task(id, task.title(), true);
                tasks.set(i, completed);
                return completed;
            }
        }
        throw new IllegalArgumentException("task not found");
    }

    private static String checkedTitle(String value) {
        if (value == null) {
            throw new IllegalArgumentException("title is required");
        }
        String title = value.strip();
        if (title.isEmpty() || title.codePoints().allMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c))) {
            throw new IllegalArgumentException("title is required");
        }
        if (title.codePointCount(0, title.length()) > MAX_TITLE_CODE_POINTS) {
            throw new IllegalArgumentException("title is longer than 80 code points");
        }
        if (title.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("title must not contain control characters");
        }
        return title;
    }
}
