public class ExamTask implements Task {
    private final String subject;
    private final String examDate;

    public ExamTask(String subject, String examDate) {
        this.subject = subject;
        this.examDate = examDate;
    }

    @Override
    public void displayTaskDetails() {
        System.out.println("Task Type: Exam | Subject: " + subject + " | Exam Date: " + examDate);
    }
}
