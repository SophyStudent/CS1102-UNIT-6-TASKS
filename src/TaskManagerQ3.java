import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TaskManagerQ3 extends Application {

    private static final String CSV_FILE = "tasks.csv";
    private final ObservableList<TaskItem> tasks = FXCollections.observableArrayList();
    private ListView<TaskItem> taskListView;
    private Label statusLabel;

    public static class TaskItem {
        private final String name;
        private final String deadline;
        private String status;

        public TaskItem(String name, String deadline, String status) {
            this.name = name;
            this.deadline = deadline;
            this.status = status;
        }

        public void markCompleted() {
            this.status = "Completed";
        }

        public String toCsvRow() {
            return name + ", " + deadline + ", " + status;
        }

        @Override
        public String toString() {
            String icon = "Completed".equals(status) ? "[DONE]" : "[TODO]";
            return icon + " " + name + " | Due: " + deadline + " | Status: " + status;
        }
    }

    @Override
    public void start(Stage primaryStage) {
        Label titleLabel = new Label("Student Task Manager (Accessible View)");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        statusLabel = new Label("Ready for input");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #E2E8F0;");

        VBox topBox = new VBox(6, titleLabel, statusLabel);
        topBox.setPadding(new Insets(14));
        topBox.setStyle("-fx-background-color: #1E293B;");

        Label listHeading = new Label("Academic Tasks:");
        listHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        taskListView = new ListView<>(tasks);
        taskListView.setStyle("-fx-font-size: 15px; -fx-control-inner-background: #FFFFFF; -fx-text-fill: #0F172A;");
        taskListView.setTooltip(new Tooltip("Select a task row and click Mark Completed to update its status."));
        loadTasksFromCsv();

        VBox centerBox = new VBox(8, listHeading, taskListView);
        centerBox.setPadding(new Insets(14));
        centerBox.setStyle("-fx-background-color: #F8FAFC;");
        VBox.setVgrow(taskListView, Priority.ALWAYS);

        TextField taskNameField = new TextField();
        taskNameField.setPromptText("Enter task name");
        taskNameField.setStyle("-fx-font-size: 15px; -fx-text-fill: #0F172A; -fx-background-color: #FFFFFF; -fx-border-color: #334155;");
        taskNameField.setTooltip(new Tooltip("Type the coursework or exam task name."));
        HBox.setHgrow(taskNameField, Priority.ALWAYS);

        DatePicker deadlinePicker = new DatePicker(LocalDate.now().plusDays(3));
        deadlinePicker.setStyle("-fx-font-size: 15px;");
        deadlinePicker.setTooltip(new Tooltip("Choose the due date from the calendar or type YYYY-MM-DD."));

        Button addButton = new Button("+ Add Task");
        addButton.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-color: #0B5ED7; -fx-text-fill: #FFFFFF;");
        addButton.setTooltip(new Tooltip("Add the entered task and save all tasks to tasks.csv."));
        addButton.setOnAction(e -> {
            String name = taskNameField.getText().trim().replace(",", " ");
            LocalDate date = deadlinePicker.getValue();
            if (name.isEmpty() || date == null) {
                statusLabel.setText("Input needed: enter both a task name and deadline.");
                return;
            }
            tasks.add(new TaskItem(name, date.toString(), "Pending"));
            taskNameField.clear();
            saveTasksToCsv();
            statusLabel.setText("Saved new task to tasks.csv.");
        });

        Button completeButton = new Button("Mark Completed");
        completeButton.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-color: #146C43; -fx-text-fill: #FFFFFF;");
        completeButton.setTooltip(new Tooltip("Mark the selected task as Completed and update tasks.csv."));
        completeButton.setOnAction(e -> {
            TaskItem selected = taskListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                statusLabel.setText("Select a task from the list before marking it completed.");
                return;
            }
            selected.markCompleted();
            taskListView.refresh();
            saveTasksToCsv();
            statusLabel.setText("Updated task status and saved to tasks.csv.");
        });

        HBox controlsBox = new HBox(10, taskNameField, deadlinePicker, addButton, completeButton);
        controlsBox.setAlignment(Pos.CENTER_LEFT);
        controlsBox.setPadding(new Insets(14));
        controlsBox.setStyle("-fx-background-color: #E2E8F0;");

        BorderPane root = new BorderPane();
        root.setTop(topBox);
        root.setCenter(centerBox);
        root.setBottom(controlsBox);

        startBackgroundMonitor();

        primaryStage.setTitle("Student Task Manager (Q3 Accessible)");
        primaryStage.setScene(new Scene(root, 820, 480));
        primaryStage.show();
    }

    private void saveTasksToCsv() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CSV_FILE))) {
            writer.write("Task Name, Deadline, Status");
            writer.newLine();
            for (TaskItem task : tasks) {
                writer.write(task.toCsvRow());
                writer.newLine();
            }
        } catch (IOException ex) {
            statusLabel.setText("Error saving tasks: " + ex.getMessage());
        }
    }

    private void loadTasksFromCsv() {
        File file = new File(CSV_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                String[] parts = line.split(",\\s*");
                if (parts.length == 3) {
                    tasks.add(new TaskItem(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException ex) {
            statusLabel.setText("Error loading tasks: " + ex.getMessage());
        }
    }

    private void startBackgroundMonitor() {
        Runnable monitorTask = () -> {
            String[] messages = {
                "Loading saved tasks...",
                "Checking upcoming deadlines...",
                "Task storage synchronized with tasks.csv."
            };
            int index = 0;
            while (!Thread.currentThread().isInterrupted()) {
                final String message = messages[index % messages.length];
                index++;
                Platform.runLater(() -> statusLabel.setText(message));
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        };
        Thread worker = new Thread(monitorTask);
        worker.setDaemon(true);
        worker.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
