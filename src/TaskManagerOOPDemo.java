public class TaskManagerOOPDemo {
    public static void main(String[] args) {
        Task[] academicTasks = {
            new AssignmentTask("CS 1102 Unit 6 JavaFX Prototype", "2026-12-24"),
            new ExamTask("CS 1102 Programming 1 Final Exam", "2027-01-05")
        };

        for (Task task : academicTasks) {
            task.displayTaskDetails();
        }
    }
}
