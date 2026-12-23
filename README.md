# Student Task Manager Application (JavaFX & OOP)

A progressive JavaFX desktop prototype and object-oriented task modeling suite developed for managing student coursework deadlines and exam milestones.

## Project Structure

- `src/TaskManagerQ1.java` — JavaFX layout construction using `BorderPane`, `VBox`, and `HBox` with aligned task inputs, `DatePicker`, `ListView`, and control buttons.
- `src/TaskManagerQ2.java` — Dynamic `setOnAction()` event handlers, automatic CSV persistence (`tasks.csv` in `Task Name, Deadline, Status` format) using `try-with-resources`, and a background daemon `Thread` updating the UI safely via `Platform.runLater()`.
- `src/TaskManagerQ3.java` — Accessible UI enhancements applying high-contrast colors, `[DONE]`/`[TODO]` textual status indicators, enlarged typography (`15px`–`20px`), and descriptive `Tooltip` helpers.
- `src/Task.java` — `Task` interface declaring `displayTaskDetails()`.
- `src/AssignmentTask.java` — `Task` implementation encapsulating assignment title and due date.
- `src/ExamTask.java` — `Task` implementation encapsulating exam subject and exam date.
- `src/TaskManagerOOPDemo.java` — Polymorphic driver demonstrating distinct `displayTaskDetails()` output across `AssignmentTask` and `ExamTask`.

## Build & Run

### Using JDK 8 (Bundled JavaFX)
```powershell
mkdir -Force out
javac -d out src/*.java
java -cp out TaskManagerQ1
java -cp out TaskManagerQ2
java -cp out TaskManagerQ3
java -cp out TaskManagerOOPDemo
```

### Using JDK 11/17/21+ with OpenJFX SDK
```powershell
mkdir -Force out
javac --module-path "/path/to/javafx-sdk/lib" --add-modules javafx.controls -d out src/*.java
java --module-path "/path/to/javafx-sdk/lib" --add-modules javafx.controls -cp out TaskManagerQ1
java --module-path "/path/to/javafx-sdk/lib" --add-modules javafx.controls -cp out TaskManagerQ2
java --module-path "/path/to/javafx-sdk/lib" --add-modules javafx.controls -cp out TaskManagerQ3
java -cp out TaskManagerOOPDemo
```
