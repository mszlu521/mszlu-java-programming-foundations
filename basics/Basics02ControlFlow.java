public class Basics02ControlFlow {
    public static void main(String[] args) {
        boolean[] completed = {true, false, true};
        int completedCount = 0;
        for (boolean done : completed) {
            if (done) {
                completedCount++;
            }
        }

        int indexedCount = 0;
        for (int index = 0; index < completed.length; index++) {
            if (completed[index]) {
                indexedCount++;
            }
        }

        int checkedCount = 0;
        while (checkedCount < completed.length) {
            checkedCount++;
        }

        System.out.println("completed=" + completedCount);
        System.out.println("indexedCompleted=" + indexedCount);
        System.out.println("pending=" + (completed.length - completedCount));
        System.out.println("itemsChecked=" + checkedCount);
    }
}
