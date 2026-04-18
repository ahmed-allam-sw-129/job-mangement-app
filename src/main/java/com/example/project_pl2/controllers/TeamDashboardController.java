package com.example.project_pl2.controllers;

import com.example.project_pl2.models.Task;
import com.example.project_pl2.models.TaskStatus;
import com.example.project_pl2.utils.Session;
import com.example.project_pl2.views.LoginView; // 💡 تم استيراد واجهة تسجيل الدخول
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader; // لم نعد بحاجتها لتحميل الـ Login لكن نبقيها لربما نحتاجها لاحقًا
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class TeamDashboardController {

    @FXML
    private ListView<Task> tasksList;

    @FXML
    private Button logoutBtn; // تم ربطه في FXML سابقًا

    private TaskService taskService = new TaskService();
    private List<Task> allTasks;



    @FXML
    public void initialize() {


        String currentMember = Session.getUser().getUsername();
        allTasks = taskService.loadTasksForMember(currentMember);
        tasksList.getItems().setAll(allTasks);


        Platform.runLater(() -> {
            try {

                String cssPath = getClass().getResource("/CSS/dashboard.css").toExternalForm();
                if (tasksList.getScene() != null) {
                    tasksList.getScene().getStylesheets().add(cssPath);
                    System.out.println("CSS loaded successfully for Team Dashboard.");
                }
            } catch (Exception e) {
                System.err.println("CSS Load Error (Team Dashboard): " + e.getMessage());
            }
        });



        tasksList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);

                if (empty || task == null) {
                    setGraphic(null);
                    getStyleClass().removeAll("high", "medium", "low");
                    setText(null);
                } else {

                    VBox taskCard = new VBox(5);
                    taskCard.setStyle("-fx-padding: 10; -fx-border-color: #ccc; -fx-border-radius: 5;");
                    taskCard.getChildren().addAll(
                            new Label(task.getTitle()),
                            new Label("Project: " + task.getProjectId()),
                            new Label("Deadline: " + task.getDeadline().toString()),
                            new Label("Status: " + task.getStatus().name()),
                            new Label("Priority: " + task.getPriority())
                    );
                    setGraphic(taskCard);


                    getStyleClass().removeAll("high", "medium", "low");
                    switch (task.getPriority().toLowerCase()) {
                        case "high": getStyleClass().add("high"); break;
                        case "medium": getStyleClass().add("medium"); break;
                        case "low": getStyleClass().add("low"); break;
                    }
                }
            }
        });


        if (logoutBtn != null) {
            logoutBtn.setOnAction(e -> logout());
        }
    }


    @FXML
    public void showAll() {
        tasksList.getItems().setAll(allTasks);
    }

    @FXML
    public void showTodo() {
        tasksList.getItems().setAll(filterByStatus("TODO"));
    }

    @FXML
    public void showInProgress() {
        tasksList.getItems().setAll(filterByStatus("IN_PROGRESS"));
    }

    @FXML
    public void showDone() {
        tasksList.getItems().setAll(filterByStatus("COMPLETED"));
    }

    private List<Task> filterByStatus(String status) {
        return allTasks.stream()
                .filter(t -> t.getStatus().name().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }


    @FXML
    public void markTodo() {
        updateSelectedTask(TaskStatus.TODO);
    }

    @FXML
    public void markInProgress() {
        updateSelectedTask(TaskStatus.IN_PROGRESS);
    }

    @FXML
    public void markDone() {
        updateSelectedTask(TaskStatus.COMPLETED);
    }

    private void updateSelectedTask(TaskStatus newStatus) {
        Task selectedTask = tasksList.getSelectionModel().getSelectedItem();
        if (selectedTask != null) {
            selectedTask.setStatus(newStatus);
            taskService.updateTask(selectedTask);
            refreshTasks();
        } else {
            System.out.println("No task selected for update.");
        }
    }


    private void refreshTasks() {
        String currentMember = Session.getUser().getUsername();
        allTasks = taskService.loadTasksForMember(currentMember);
        tasksList.getItems().setAll(allTasks); // يعرض جميع المهام بعد التحديث
    }


    @FXML
    private void logout() {
        System.out.println("Team Member Logging Out and navigating to Login View.");

        try {

            Session.setUser(null);


            Stage currentStage = (Stage) tasksList.getScene().getWindow();


            LoginView loginView = new LoginView(currentStage);


            Scene loginScene = new Scene(loginView.getLayout());


            currentStage.setTitle("Login");
            currentStage.setScene(loginScene);
            currentStage.sizeToScene();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("An unexpected error occurred during logout: " + e.getMessage());
  }
 }
}