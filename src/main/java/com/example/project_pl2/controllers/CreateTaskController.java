package com.example.project_pl2.controllers;

import com.example.project_pl2.models.Project;
import com.example.project_pl2.models.Task;
import com.example.project_pl2.models.TaskStatus;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors; // 💡 تم إضافة هذا

public class CreateTaskController {


    @FXML
    private ComboBox<String> projectCombo;

    @FXML
    private TextField taskTitleField;

    @FXML
    private TextArea taskDescriptionField;

    @FXML
    private ComboBox<TaskStatus> taskStatusCombo;

    @FXML
    private ComboBox<String> priorityCombo;

    @FXML
    private ComboBox<String> assignedToCombo;

    @FXML
    private DatePicker deadlinePicker; // 💡 جديد: لاختيار تاريخ الاستحقاق

    @FXML
    private Button createTaskBtn;

    @FXML
    private Button cancelBtn;

    private final String PROJECTS_FILE = "project.txt";
    private final String TASKS_FILE = "tasks.txt";

    @FXML
    public void initialize() {
        // Load projects
        projectCombo.getItems().addAll(loadProjectsFromFile());

        // Status ComboBox
        taskStatusCombo.getItems().setAll(TaskStatus.values());
        taskStatusCombo.setValue(TaskStatus.TODO);

        // Priority ComboBox
        priorityCombo.getItems().addAll("Low", "Medium", "High");
        priorityCombo.setValue("Medium");

        // 💡 جديد: تحميل أسماء أعضاء الفريق
        assignedToCombo.getItems().addAll(loadTeamMembersFromFile());
        assignedToCombo.getSelectionModel().selectFirst();

        // 💡 جديد: تعيين تاريخ الاستحقاق الافتراضي
        deadlinePicker.setValue(LocalDate.now().plusDays(7));

        // Buttons
        createTaskBtn.setOnAction(e -> saveTask());
        cancelBtn.setOnAction(e -> closeWindow());
    }

    // 💡 جديد: دالة لتحميل أسماء أعضاء الفريق
    private List<String> loadTeamMembersFromFile() {
        // ⚠ ملاحظة: يجب عليك تعديل هذا الجزء ليناسب طريقة قراءة المستخدمين لديك
        // (على سبيل المثال، من ملف users.txt والفلترة حسب الدور Role.TEAM_MEMBER)

        List<String> members = new ArrayList<>();
        // أسماء افتراضية للتجربة (استبدلها بالأسماء الحقيقية)
        members.add("team1");
        members.add("mohamed");
        return members;
    }

    // Load project names
    private List<String> loadProjectsFromFile() {
        List<String> projects = new ArrayList<>();
        try {
            Path path = Paths.get(PROJECTS_FILE);
            if (!Files.exists(path)) return projects;

            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                // يفترض أن التنسيق هو ID|Name|Description|...
                String[] parts = line.split("\\|");
                if (parts.length >= 2) projects.add(parts[1]);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return projects;
    }

    private void saveTask() {
        String projectName = projectCombo.getValue();
        String title = taskTitleField.getText().trim();
        String description = taskDescriptionField.getText().trim();
        TaskStatus status = taskStatusCombo.getValue();
        String priority = priorityCombo.getValue();

        // 💡 قيم جديدة
        String assignedTo = assignedToCombo.getValue();
        LocalDate deadline = deadlinePicker.getValue();

        if (projectName == null || projectName.isEmpty() || title.isEmpty() || assignedTo == null || deadline == null) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Project, Title, Team Member, and Deadline are required!");
            return;
        }

        // Get projectId
        String projectId = getProjectIdByName(projectName);
        if (projectId == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Selected project not found!");
            return;
        }

        // Create Task object (تم تحديث المعاملات)
        Task task = new Task(
                UUID.randomUUID().toString(),
                title,
                description,
                projectId,
                assignedTo, // 💡 تم تمريره الآن
                deadline // 💡 تم تمريره الآن
        );
        task.setStatus(status); // هذا تم تعيينه مرة أخرى للتأكد
        task.setPriority(priority);

        // Save Task to file
        saveTaskToFile(task);

        // Update Project object (هذا الجزء يعتمد على وجود الدالة addTask)
        Project project = loadProjectById(projectId);
        if (project != null) {
            // ملاحظة: هذا التعديل يتطلب أن تكون Project.java قابلة للتعديل
            //project.addTask(task);
        }

        showAlert(Alert.AlertType.INFORMATION, "Success", "Task created successfully!");
        closeWindow();
    }

    private String getProjectIdByName(String name) {
        // ... (لا حاجة للتغيير)
        try {
            Path path = Paths.get(PROJECTS_FILE);
            if (!Files.exists(path)) return null;

            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                String[] parts = line.split("\\|");
                if (parts.length >= 2 && parts[1].equals(name)) {
                    return parts[0];
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void saveTaskToFile(Task task) {
        try {
            Path path = Paths.get(TASKS_FILE);
            if (!Files.exists(path)) Files.createFile(path);

            // ✅ الترتيب الصحيح للحقول الثمانية: ID|Title|Desc|ProjID|AssignedTo|Status|Priority|Deadline
            String line = task.getId() + "|" +
                    task.getTitle() + "|" +
                    task.getDescription().replace("|", "/") + "|" +
                    task.getProjectId() + "|" +
                    task.getAssignedTo() + "|" + // 💡 حقل 5
                    task.getStatus().name() + "|" +
                    task.getPriority() + "|" +
                    task.getDeadline().toString() + // 💡 حقل 8
                    System.lineSeparator();

            Files.write(path, line.getBytes(), StandardOpenOption.APPEND);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Project loadProjectById(String id) {
        // ... (لا حاجة للتغيير)
        try {
            Path path = Paths.get(PROJECTS_FILE);
            if (!Files.exists(path)) return null;

            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                // ملاحظة: Project.fromFileString يجب أن يكون موجودًا
                // Project p = Project.fromFileString(line);
                // if (p != null && p.getId().equals(id)) {
                //     return p;
                // }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void closeWindow() {
        Stage stage = (Stage) createTaskBtn.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type, msg, ButtonType.OK);
        alert.setHeaderText(title);
        alert.showAndWait();
  }
}