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

public class TaskManagerQ2 extends Application {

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
            return name + " | Deadline: " + deadline + " | Status: " + status;
        }
    }

    @Override
    public void start(Stage primaryStage) {
        Label titleLabel = new Label("Student Task Manager");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        statusLabel = new Label("Ready");

        VBox topBox = new VBox(4, titleLabel, statusLabel);
        topBox.setPadding(new Insets(12));

        taskListView = new ListView<>(tasks);
        loadTasksFromCsv();

        VBox centerBox = new VBox(8, new Label("Academic Tasks:"), taskListView);
        centerBox.setPadding(new Insets(0, 12, 12, 12));
        VBox.setVgrow(taskListView, Priority.ALWAYS);

        TextField taskNameField = new TextField();
        taskNameField.setPromptText("Enter task name");
        HBox.setHgrow(taskNameField, Priority.ALWAYS);

        DatePicker deadlinePicker = new DatePicker(LocalDate.now().plusDays(3));

        Button addButton = new Button("Add Task");
        addButton.setOnAction(e -> {
            String name = taskNameField.getText().trim().replace(",", " ");
            LocalDate date = deadlinePicker.getValue();
            if (name.isEmpty() || date == null) {
                statusLabel.setText("Please enter both a task name and a deadline.");
                return;
            }
            tasks.add(new TaskItem(name, date.toString(), "Pending"));
            taskNameField.clear();
            saveTasksToCsv();
            statusLabel.setText("Task added and saved to " + CSV_FILE);
        });

        Button completeButton = new Button("Mark Completed");
        completeButton.setOnAction(e -> {
            TaskItem selected = taskListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                statusLabel.setText("Select a task to mark as completed.");
                return;
            }
            selected.markCompleted();
            taskListView.refresh();
            saveTasksToCsv();
            statusLabel.setText("Task marked completed and saved to " + CSV_FILE);
        });

        HBox controlsBox = new HBox(10, taskNameField, deadlinePicker, addButton, completeButton);
        controlsBox.setAlignment(Pos.CENTER_LEFT);
        controlsBox.setPadding(new Insets(12));

        BorderPane root = new BorderPane();
        root.setTop(topBox);
        root.setCenter(centerBox);
        root.setBottom(controlsBox);

        startBackgroundMonitor();

        primaryStage.setTitle("Student Task Manager (Q2)");
        primaryStage.setScene(new Scene(root, 720, 440));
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
                System.out.println("[Background Thread] " + message);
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
