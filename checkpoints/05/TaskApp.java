public class TaskApp {
    private static final int MAX_TITLE_CODE_POINTS = 80;

    public record Task(int id, String title, boolean done) {
        public Task {
            if (id < 1) {
                throw new IllegalArgumentException("id must be positive");
            }
            title = checkedTitle(title);
        }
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

    public static void main(String[] args) {
        Task task = new Task(1, "  阅读 Java 文档  ", false);
        System.out.println("id=" + task.id());
        System.out.println("title=" + task.title());
        System.out.println("done=" + task.done());
        try {
            new Task(2, "   ", false);
            throw new AssertionError("空标题应被拒绝");
        } catch (IllegalArgumentException error) {
            System.out.println("空标题已拒绝：" + error.getMessage());
        }
    }
}
