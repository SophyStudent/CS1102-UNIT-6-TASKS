import javafx.application.Application;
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

public class TaskManagerQ1 extends Application {

    @Override
    public void start(Stage primaryStage) {
        Label titleLabel = new Label("Student Task Manager");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox topBox = new VBox(4, titleLabel, new Label("Organize coursework deadlines and exam milestones"));
        topBox.setPadding(new Insets(12));

        ListView<String> taskListView = new ListView<>();
        taskListView.getItems().addAll(
            "CS 1102 Unit 6 Assignment | Deadline: 2026-12-24 | Status: Pending",
            "Calculus Quiz Review | Deadline: 2026-12-20 | Status: Pending"
        );

        VBox centerBox = new VBox(8, new Label("Academic Tasks:"), taskListView);
        centerBox.setPadding(new Insets(0, 12, 12, 12));
        VBox.setVgrow(taskListView, Priority.ALWAYS);

        TextField taskNameField = new TextField();
        taskNameField.setPromptText("Enter task name");
        HBox.setHgrow(taskNameField, Priority.ALWAYS);

        DatePicker deadlinePicker = new DatePicker();
        deadlinePicker.setPromptText("Select deadline");

        Button addButton = new Button("Add Task");
        Button completeButton = new Button("Mark Completed");

        HBox controlsBox = new HBox(10, taskNameField, deadlinePicker, addButton, completeButton);
        controlsBox.setAlignment(Pos.CENTER_LEFT);
        controlsBox.setPadding(new Insets(12));

        BorderPane root = new BorderPane();
        root.setTop(topBox);
        root.setCenter(centerBox);
        root.setBottom(controlsBox);

        Scene scene = new Scene(root, 720, 420);
        primaryStage.setTitle("Student Task Manager (Q1)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
