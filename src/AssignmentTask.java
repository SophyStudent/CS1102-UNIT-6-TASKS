public class AssignmentTask implements Task {
    private final String title;
    private final String dueDate;

    public AssignmentTask(String title, String dueDate) {
        this.title = title;
        this.dueDate = dueDate;
    }

    @Override
    public void displayTaskDetails() {
        System.out.println("Task Type: Assignment | Title: " + title + " | Due Date: " + dueDate);
    }
}
