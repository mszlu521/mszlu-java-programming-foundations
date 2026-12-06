public class Basics03Methods {
    public static void main(String[] args) {
        boolean[] completed = {true, false, true};
        int completedCount = countCompleted(completed);
        int pendingCount = completed.length - completedCount;

        System.out.println("completed=" + completedCount);
        System.out.println("pending=" + pendingCount);
    }

    static int countCompleted(boolean[] completed) {
        int count = 0;
        for (boolean done : completed) {
            if (done) {
                count++;
            }
        }
        return count;
    }
}
