package com.example.project_pl2.controllers;


import com.example.project_pl2.models.Project;
import com.example.project_pl2.models.Task;
import com.example.project_pl2.models.TaskStatus;
import com.example.project_pl2.views.ProjectDashboardView;
import javafx.application.Platform;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


public class ProjectDashboardController {

    private final ProjectDashboardView view;
    private final Project project;
    private final TaskService taskService;
    private List<Task> currentTasks;

    public ProjectDashboardController(ProjectDashboardView view, Project project) {
        this.view = view;
        this.project = project;
        this.taskService = new TaskService();
        this.currentTasks = project.getTasks();

        updateDashboardMetrics();
        setupFilterHandlers();
        displayTasks(currentTasks);
    }


    public void updateDashboardMetrics() {
        long totalTasks = project.getTasks().size();
        if (totalTasks == 0) {
            view.getProgressBar().setProgress(0);
            view.getProgressPercentLabel().setText("0%");
            view.getTodoCountLabel().setText("0");
            view.getInProgressCountLabel().setText("0");
            view.getDoneCountLabel().setText("0");
            return;
        }

        long doneCount = project.getTasks().stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long inProgressCount = project.getTasks().stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();

        long todoCount = totalTasks - doneCount - inProgressCount;

        double progress = (double) doneCount / totalTasks;

        view.getProgressBar().setProgress(progress);
        view.getProgressPercentLabel().setText(String.format("%.0f%%", progress * 100));

        view.getTodoCountLabel().setText(String.valueOf(todoCount));
        view.getInProgressCountLabel().setText(String.valueOf(inProgressCount));
        view.getDoneCountLabel().setText(String.valueOf(doneCount));
    }


    private void setupFilterHandlers() {

        view.getBackButton().setOnAction(e -> handleBackToProjects());



        view.getAllFilterButton().setOnAction(e -> applyFilter(null));
        view.getTodoFilterButton().setOnAction(e -> applyFilter(TaskStatus.TODO));
        view.getInProgressFilterButton().setOnAction(e -> applyFilter(TaskStatus.IN_PROGRESS));
        view.getDoneFilterButton().setOnAction(e -> applyFilter(TaskStatus.COMPLETED));
    }




    private void applyFilter(TaskStatus status) {

        if (status == null) {
            currentTasks = project.getTasks();
        } else {
            currentTasks = project.getTasks().stream()
                    .filter(t -> t.getStatus() == status)
                    .collect(Collectors.toList());
        }

        updateFilterButtonStyles(status);
        displayTasks(currentTasks);
    }





    private void updateFilterButtonStyles(TaskStatus activeStatus) {

        String base = "-fx-background-radius: 5px; -fx-padding: 8px 15px;";
        String active = base + "-fx-background-color: #007bff; -fx-text-fill: white;";
        base += "-fx-background-color: white; -fx-text-fill: #333;";

        view.getAllFilterButton().setStyle(activeStatus == null ? active : base);
        view.getTodoFilterButton().setStyle(activeStatus == TaskStatus.TODO ? active : base);
        view.getInProgressFilterButton().setStyle(activeStatus == TaskStatus.IN_PROGRESS ? active : base);
        view.getDoneFilterButton().setStyle(activeStatus == TaskStatus.COMPLETED ? active:base);
    }

    private void displayTasks(List<Task> tasksToDisplay) {
        view.getTasksListContainer().getChildren().clear();
        if (tasksToDisplay.isEmpty()) {

            return;
        }

        for (Task task : tasksToDisplay) {
            VBox taskCard = view.createTaskCard(task, this);
            view.getTasksListContainer().getChildren().add(taskCard);
        }
    }


    public void handleEditAssignedTo(Task task) {
        TextInputDialog dialog = new TextInputDialog(task.getAssignedTo());
        dialog.setTitle("Assign Task");
        dialog.setHeaderText("Assign task to a team member");
        dialog.setContentText("Username:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newManager -> {

            task.setAssignedTo(newManager);


            taskService.updateTask(task);

            displayTasks(currentTasks);
            showStatusAlert(AlertType.INFORMATION, "Success", "Task assigned to " + newManager);
        });
    }


    public void handleDeleteTask(Task task) {
        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete Task: " + task.getTitle());
        confirm.setContentText("Are you sure you want to delete this task? This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {


            taskService.deleteTask(task.getId());


            project.getTasks().remove(task);



            updateDashboardMetrics();
            applyFilter(null);
            showStatusAlert(AlertType.INFORMATION, "Deleted", "Task deleted successfully.");
        }
    }


    private void handleBackToProjects() {
        if (view.getLayout().getScene() != null && view.getLayout().getScene().getWindow() != null) {
            view.getLayout().getScene().getWindow().hide();
        }

    }

    private void showStatusAlert(AlertType type, String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
  });
}
}