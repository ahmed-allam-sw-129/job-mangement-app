//package com.example.project_pl2.controllers;
//
//import com.example.project_pl2.models.Project;
//import com.example.project_pl2.models.Task;
//import com.example.project_pl2.models.TaskStatus;
//import com.example.project_pl2.views.ProjectDashboardView;
//import javafx.fxml.FXML;
//import javafx.fxml.FXMLLoader;
//import javafx.geometry.Insets;
//import javafx.scene.Node;
//import javafx.scene.Parent;
//import javafx.scene.Scene;
//import javafx.scene.control.Button;
//import javafx.scene.control.Label;
//import javafx.scene.control.ProgressBar;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.VBox;
//import javafx.stage.Stage;
//
//import java.io.IOException;
//import java.nio.file.*;
//import java.util.ArrayList;
//import java.util.List;
//
//public class PMDashboardController {
//
//    @FXML
//    private VBox projectsContainer;
//
//    @FXML
//    private Button createProjectBtn;
//
//    @FXML
//    private Button createTaskBtn;
//
//    @FXML
//    private Button logoutBtn;
//
//    private static final String PROJECTS_FILE = "projects.txt";
//    private static final String TASKS_FILE = "tasks.txt";
//
//    @FXML
//    public void initialize() {
//        refreshProjectsUI();
//
//        createProjectBtn.setOnAction(e -> openCreateProject());
//        createTaskBtn.setOnAction(e -> openCreateTask());
//    }
//
//    // ============================================================
//    private List<Project> loadProjects() {
//        List<Project> list = new ArrayList<>();
//
//        try {
//            Path path = Paths.get(PROJECTS_FILE);
//            if (!Files.exists(path)) return list;
//
//            List<String> lines = Files.readAllLines(path);
//
//            for (String line : lines) {
//                Project p = Project.fromFileString(line);
//                if (p != null) {
//                    p.getTasks().addAll(loadTasksForProject(p.getId()));
//                    list.add(p);
//                }
//            }
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//
//        return list;
//    }
//
//    private List<Task> loadTasksForProject(String projectId) {
//        List<Task> tasks = new ArrayList<>();
//        try {
//            Path path = Paths.get(TASKS_FILE);
//            if (!Files.exists(path)) return tasks;
//
//            List<String> lines = Files.readAllLines(path);
//            for (String line : lines) {
//                String[] parts = line.split("\\|");
//                if (parts.length >= 6 && parts[3].equals(projectId)) {
//                    Task task = new Task(
//                            parts[0],
//                            parts[1],
//                            parts[2],
//                            parts[3],
//                            null,
//                            null
//                    );
//                    task.setStatus(TaskStatus.valueOf(parts[4]));
//                    task.setPriority(parts[5]);
//                    tasks.add(task);
//                }
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return tasks;
//    }
//
//    // ============================================================
//    public void refreshProjectsUI() {
//        projectsContainer.getChildren().clear();
//        List<Project> projects = loadProjects();
//
//        for (Project p : projects) {
//            projectsContainer.getChildren().add(createProjectCard(p));
//        }
//    }
//
//    private Node createProjectCard(Project project) {
//        VBox card = new VBox(10);
//        card.setPadding(new Insets(15));
//        card.setPrefWidth(350);
//        card.setStyle(
//                "-fx-background-color: white;" +
//                        "-fx-background-radius: 12;" +
//                        "-fx-border-radius: 12;" +
//                        "-fx-effect: dropshadow(two-pass-box, rgba(0,0,0,0.1), 7, 0, 0, 3);"
//        );
//
//        Label title = new Label(project.getName());
//        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
//
//        Label desc = new Label(project.getDescription());
//        desc.setWrapText(true);
//        desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");
//
//        Label deadline = new Label("Deadline: " + project.getDeadline());
//        if (project.isOverdue()) {
//            deadline.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
//        }
//
//        double progressValue = project.getProgress();
//        String statusText;
//
//        if (progressValue == 0) statusText = "Not Started";
//        else if (progressValue < 1) statusText = "In Progress";
//        else statusText = "Completed";
//
//        Label status = new Label("Status: " + statusText);
//        status.setStyle("-fx-font-size: 12px; -fx-text-fill: #2a72ff;");
//
//        ProgressBar progress = new ProgressBar(progressValue);
//        progress.setPrefWidth(250);
//        if (progressValue < 0.33) progress.setStyle("-fx-accent: #ff5252;");
//        else if (progressValue < 0.66) progress.setStyle("-fx-accent: #ffb338;");
//        else progress.setStyle("-fx-accent: #4CAF50;");
//
//        Label counters = new Label(
//                "To Do: " + project.getTodoCount() +
//                        " | In Progress: " + project.getInProgressCount() +
//                        " | Completed: " + project.getCompletedCount()
//        );
//        counters.setStyle("-fx-font-size: 12px; -fx-text-fill: #444;");
//
//        HBox btnRow = new HBox(10);
//        Button openBtn = new Button("📂 Open");
//        Button deleteBtn = new Button("🗑 Delete");
//
//        openBtn.setStyle("-fx-background-color: #0a84ff; -fx-text-fill: white; -fx-background-radius: 8;");
//        deleteBtn.setStyle("-fx-background-color: #ff5c5c; -fx-text-fill: white; -fx-background-radius: 8;");
//
//        // 🔹 تعديل Open ليفتح ProjectDashboardView
//        openBtn.setOnAction(e -> openProjectDashboard(project));
//        deleteBtn.setOnAction(e -> deleteProject(project.getId()));
//
//        btnRow.getChildren().addAll(openBtn, deleteBtn);
//
//        card.getChildren().addAll(title, desc, deadline, status, progress, counters, btnRow);
//        return card;
//    }
//
//    private void openProjectDashboard(Project project) {
//        ProjectDashboardView view = new ProjectDashboardView(project);
//        Stage stage = new Stage();
//        stage.setTitle("Project Dashboard - " + project.getName());
//        stage.setScene(new Scene(view.getLayout(), 950, 700));
//        stage.show();
//    }
//
//    private void deleteProject(String projectId) {
//        try {
//            Path path = Paths.get(PROJECTS_FILE);
//            if (!Files.exists(path)) return;
//
//            List<String> lines = Files.readAllLines(path);
//            List<String> updated = new ArrayList<>();
//
//            for (String line : lines) {
//                if (!line.startsWith(projectId)) updated.add(line);
//            }
//
//            Files.write(path, updated);
//            refreshProjectsUI();
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    @FXML
//    private void openCreateProject() {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/CreateProject.fxml"));
//            Parent root = loader.load();
//
//            CreateProjectController controller = loader.getController();
//            controller.setDashboardController(this);
//
//            Stage stage = new Stage();
//            stage.setTitle("Create Project");
//            stage.setScene(new Scene(root));
//            stage.show();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    @FXML
//    private void openCreateTask() {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/CreateTask.fxml"));
//            Parent root = loader.load();
//
//            Stage stage = new Stage();
//            stage.setTitle("Create Task");
//            stage.setScene(new Scene(root));
//            stage.show();
//
//            stage.setOnHiding(e -> refreshProjectsUI());
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    @FXML
//    private void logout() {
//        System.out.println("Logout clicked!");
//    }

//package com.example.project_pl2.controllers;
//
//import com.example.project_pl2.models.Project;
//import com.example.project_pl2.models.Task;
//import com.example.project_pl2.models.TaskStatus;
//import com.example.project_pl2.views.ProjectDashboardView;
//import javafx.fxml.FXML;
//import javafx.fxml.FXMLLoader;
//import javafx.geometry.Insets;
//import javafx.scene.Node;
//import javafx.scene.Parent;
//import javafx.scene.Scene;
//import javafx.scene.control.*;
//import javafx.scene.layout.*;
//import javafx.stage.Stage;
//
//import java.io.IOException;
//import java.nio.file.*;
//import java.util.ArrayList;
//import java.util.List;
//
//public class PMDashboardController {
//
//    @FXML
//    private VBox projectsContainer;
//
//    @FXML
//    private Button createProjectBtn;
//
//    @FXML
//    private Button createTaskBtn;
//
//    @FXML
//    private Button logoutBtn;
//
//    private static final String PROJECTS_FILE = "project.txt";
//    private static final String TASKS_FILE = "tasks.txt";
//
//    @FXML
//    public void initialize() {
//        refreshProjectsUI();
//
//        createProjectBtn.setOnAction(e -> openCreateProject());
//        createTaskBtn.setOnAction(e -> openCreateTask());
//    }
//
//    // ============================================================
//    private List<Project> loadProjects() {
//        List<Project> list = new ArrayList<>();
//
//        try {
//            Path path = Paths.get(PROJECTS_FILE);
//            if (!Files.exists(path)) return list;
//
//            List<String> lines = Files.readAllLines(path);
//
//            for (String line : lines) {
//                Project p = Project.fromFileString(line);
//                if (p != null) {
//                    p.getTasks().addAll(loadTasksForProject(p.getId()));
//                    list.add(p);
//                }
//            }
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//
//        return list;
//    }
//
//    private List<Task> loadTasksForProject(String projectId) {
//        List<Task> tasks = new ArrayList<>();
//        try {
//            Path path = Paths.get(TASKS_FILE);
//            if (!Files.exists(path)) return tasks;
//
//            List<String> lines = Files.readAllLines(path);
//            for (String line : lines) {
//                String[] parts = line.split("\\|");
//                if (parts.length >= 6 && parts[3].equals(projectId)) {
//                    Task task = new Task(
//                            parts[0],
//                            parts[1],
//                            parts[2],
//                            parts[3],
//                            null,
//                            null
//                    );
//                    task.setStatus(TaskStatus.valueOf(parts[4]));
//                    task.setPriority(parts[5]);
//                    tasks.add(task);
//                }
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return tasks;
//    }
//
//    // ============================================================
//    public void refreshProjectsUI() {
//        projectsContainer.getChildren().clear();
//        List<Project> projects = loadProjects();
//
//        for (Project p : projects) {
//            projectsContainer.getChildren().add(createProjectCard(p));
//        }
//    }
//
//    private Node createProjectCard(Project project) {
//        VBox card = new VBox(10);
//        card.setPadding(new Insets(15));
//        card.setPrefWidth(350);
//        card.setStyle(
//                "-fx-background-color: white;" +
//                        "-fx-background-radius: 12;" +
//                        "-fx-border-radius: 12;" +
//                        "-fx-effect: dropshadow(two-pass-box, rgba(0,0,0,0.1), 7, 0, 0, 3);"
//        );
//
//        Label title = new Label(project.getName());
//        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
//
//        Label desc = new Label(project.getDescription());
//        desc.setWrapText(true);
//        desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");
//
//        Label deadline = new Label("Deadline: " + project.getDeadline());
//        if (project.isOverdue()) {
//            deadline.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
//        }
//
//        double progressValue = project.getProgress();
//        String statusText;
//
//        if (progressValue == 0) statusText = "Not Started";
//        else if (progressValue < 1) statusText = "In Progress";
//        else statusText = "Completed";
//
//        Label status = new Label("Status: " + statusText);
//        status.setStyle("-fx-font-size: 12px; -fx-text-fill: #2a72ff;");
//
//        ProgressBar progress = new ProgressBar(progressValue);
//        progress.setPrefWidth(250);
//        if (progressValue < 0.33) progress.setStyle("-fx-accent: #ff5252;");
//        else if (progressValue < 0.66) progress.setStyle("-fx-accent: #ffb338;");
//        else progress.setStyle("-fx-accent: #4CAF50;");
//
//        Label counters = new Label(
//                "To Do: " + project.getTodoCount() +
//                        " | In Progress: " + project.getInProgressCount() +
//                        " | Completed: " + project.getCompletedCount()
//        );
//        counters.setStyle("-fx-font-size: 12px; -fx-text-fill: #444;");
//
//        HBox btnRow = new HBox(10);
//        Button openBtn = new Button("📂 Open");
//        Button deleteBtn = new Button("🗑 Delete");
//
//        openBtn.setStyle("-fx-background-color: #0a84ff; -fx-text-fill: white; -fx-background-radius: 8;");
//        deleteBtn.setStyle("-fx-background-color: #ff5c5c; -fx-text-fill: white; -fx-background-radius: 8;");
//
//        openBtn.setOnAction(e->openProjectDashboard(project));
//        deleteBtn.setOnAction(e -> deleteProject(project.getId()));
//
//        btnRow.getChildren().addAll(openBtn, deleteBtn);
//
//        card.getChildren().addAll(title, desc, deadline, status, progress, counters, btnRow);
//        return card;
//    }
//
//
//
//    private void openProjectDashboard(Project project) {
//        // إنشاء الـ View
//        ProjectDashboardView view = new ProjectDashboardView(project);
//
//        // إنشاء Stage جديدة
//        Stage stage = new Stage();
//        stage.setTitle("Project Dashboard - " + project.getName());
//        stage.setScene(new Scene(view.getLayout(), 1000, 700));
//    stage.show();
//    }
//
//
//    private void deleteProject(String projectId) {
//        try {
//            Path path = Paths.get(PROJECTS_FILE);
//            if (!Files.exists(path)) return;
//
//            List<String> lines = Files.readAllLines(path);
//            List<String> updated = new ArrayList<>();
//
//            for (String line : lines) {
//                if (!line.startsWith(projectId)) updated.add(line);
//            }
//
//            Files.write(path, updated);
//            refreshProjectsUI();
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    @FXML
//    private void openCreateProject() {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/CreateProject.fxml"));
//            Parent root = loader.load();
//
//            CreateProjectController controller = loader.getController();
//            controller.setDashboardController(this);  // 🔹 مهم جدًا
//
//            Stage stage = new Stage();
//            stage.setTitle("Create Project");
//            stage.setScene(new Scene(root));
//            stage.show();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    @FXML
//    private void openCreateTask() {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/CreateTask.fxml"));
//            Parent root = loader.load();
//
//            Stage stage = new Stage();
//            stage.setTitle("Create Task");
//            stage.setScene(new Scene(root));
//            stage.show();
//
//            stage.setOnHiding(e -> refreshProjectsUI());
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//
//
//
//    @FXML
//    private void logout() {
//        System.out.println("Logout clicked!");
// }

//}
package com.example.project_pl2.controllers;

import com.example.project_pl2.models.Project;
import com.example.project_pl2.models.Task;
import com.example.project_pl2.models.TaskStatus;
import com.example.project_pl2.utils.Session;
import com.example.project_pl2.views.LoginView;
import com.example.project_pl2.views.ProjectDashboardView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class PMDashboardController {

    @FXML
    private VBox projectsContainer;

    @FXML
    private Button createProjectBtn;

    @FXML
    private Button createTaskBtn;

    @FXML
    private Button logoutBtn;

    private static final String PROJECTS_FILE = "project.txt";
    private static final String TASKS_FILE = "tasks.txt";

    @FXML
    public void initialize() {

        refreshProjectsUI();

        createProjectBtn.setOnAction(e -> openCreateProject());
        createTaskBtn.setOnAction(e -> openCreateTask());
    }


    private List<Project> loadProjects() {
        List<Project> list = new ArrayList<>();

        try {
            Path path = Paths.get(PROJECTS_FILE);
            if (!Files.exists(path)) return list;

            List<String> lines = Files.readAllLines(path);

            for (String line : lines) {
                Project p = Project.fromFileString(line);
                if (p != null) {
                    p.getTasks().addAll(loadTasksForProject(p.getId()));
                    list.add(p);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return list;
    }


    private List<Task> loadTasksForProject(String projectId) {
        List<Task> tasks = new ArrayList<>();
        try {
            Path path = Paths.get(TASKS_FILE);
            if (!Files.exists(path)) return tasks;

            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                String[] parts = line.split("\\|");


                if (parts.length >= 8 && parts[3].equals(projectId)) {

                    Task task = new Task(
                            parts[0],
                            parts[1],
                            parts[2],
                            parts[3],
                            parts[4],
                            parts[5],
                            parts[6],
                            parts[7]
                    );

                    tasks.add(task);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return tasks;
    }


    public void refreshProjectsUI() {
        projectsContainer.getChildren().clear();
        List<Project> projects = loadProjects();

        for (Project p : projects) {
            projectsContainer.getChildren().add(createProjectCard(p));
        }
    }

    private Node createProjectCard(Project project) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setPrefWidth(350);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-effect: dropshadow(two-pass-box, rgba(0,0,0,0.1), 7, 0, 0, 3);"
        );

        Label title = new Label(project.getName());
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label desc = new Label(project.getDescription());
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");

        Label deadline = new Label("Deadline: " + project.getDeadline());
        if (project.isOverdue()) {
            deadline.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }

        double progressValue = project.getProgress();
        String statusText;

        if (progressValue == 0) statusText = "Not Started";
        else if (progressValue < 1) statusText = "In Progress";
        else statusText = "Completed";

        Label status = new Label("Status: " + statusText);
        status.setStyle("-fx-font-size: 12px; -fx-text-fill: #2a72ff;");

        ProgressBar progress = new ProgressBar(progressValue);
        progress.setPrefWidth(250);
        if (progressValue < 0.33) progress.setStyle("-fx-accent: #ff5252;");
        else if (progressValue < 0.66) progress.setStyle("-fx-accent: #ffb338;");
        else progress.setStyle("-fx-accent: #4CAF50;");

        Label counters = new Label(
                "To Do: " + project.getTodoCount() +
                        " | In Progress: " + project.getInProgressCount() +
                        " | Completed: " + project.getCompletedCount()
        );
        counters.setStyle("-fx-font-size: 12px; -fx-text-fill: #444;");

        HBox btnRow = new HBox(10);
        Button openBtn = new Button("📂 Open");
        Button deleteBtn = new Button("🗑 Delete");

        openBtn.setStyle("-fx-background-color: #0a84ff; -fx-text-fill: white; -fx-background-radius: 8;");
        deleteBtn.setStyle("-fx-background-color: #ff5c5c; -fx-text-fill: white; -fx-background-radius: 8;");

        openBtn.setOnAction(e->openProjectDashboard(project));
        deleteBtn.setOnAction(e -> deleteProject(project.getId()));

        btnRow.getChildren().addAll(openBtn, deleteBtn);

        card.getChildren().addAll(title, desc, deadline, status, progress, counters, btnRow);
        return card;
    }



    private void openProjectDashboard(Project project) {

        ProjectDashboardView view = new ProjectDashboardView(project);


        Stage stage = new Stage();
        stage.setTitle("Project Dashboard - " + project.getName());
        stage.setScene(new Scene(view.getLayout(), 1000, 700));
        stage.show();
    }


    private void deleteProject(String projectId) {
        try {
            Path path = Paths.get(PROJECTS_FILE);
            if (!Files.exists(path)) return;

            List<String> lines = Files.readAllLines(path);
            List<String> updated = new ArrayList<>();

            for (String line : lines) {
                if (!line.startsWith(projectId)) updated.add(line);
            }

            Files.write(path, updated);
            refreshProjectsUI();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openCreateProject() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/CreateProject.fxml"));
            Parent root = loader.load();

            CreateProjectController controller = loader.getController();
            controller.setDashboardController(this);

            Stage stage = new Stage();
            stage.setTitle("Create Project");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openCreateTask() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/CreateTask.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Create Task");
            stage.setScene(new Scene(root));
            stage.show();


            stage.setOnHiding(e -> refreshProjectsUI());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @FXML
    private void logout() {
        try {

            Session.setUser(null);


            Stage currentStage = (Stage) projectsContainer.getScene().getWindow();


            LoginView loginView = new LoginView(currentStage);


            Scene loginScene = new Scene(loginView.getLayout());


            currentStage.setTitle("Login");
            currentStage.setScene(loginScene);
            currentStage.centerOnScreen();
            currentStage.sizeToScene();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("An unexpected error occurred during logout: " + e.getMessage());
   }
  }
}
