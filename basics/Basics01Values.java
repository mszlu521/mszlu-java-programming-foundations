public class Basics01Values {
    public static void main(String[] args) {
        int studyDays = 5;
        int minutesPerDay = 45;
        int totalMinutes = studyDays * minutesPerDay;
        double totalHours = totalMinutes / 60.0;
        String subject = "Java 基础";
        boolean meetsPlan = totalMinutes >= 180;

        System.out.println("subject=" + subject);
        System.out.println("totalMinutes=" + totalMinutes);
        System.out.println("totalHours=" + totalHours);
        System.out.println("meetsPlan=" + meetsPlan);
        System.out.println("integerDivision=" + (totalMinutes / 60));
    }
}
