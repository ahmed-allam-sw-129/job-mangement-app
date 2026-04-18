package com.example.project_pl2.controllers;

import com.example.project_pl2.models.Project;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.UUID;

public class CreateProjectController {

    @FXML
    private TextField projectNameField;

    @FXML
    private TextArea projectDescriptionField;

    @FXML
    private DatePicker projectDeadlineField;

    @FXML
    private Button createBtn;

    @FXML
    private Button cancelBtn;

    // Reference to Dashboard
    private PMDashboardController dashboardController;

    private final String PROJECTS_FILE = "project.txt";


    public void setDashboardController(PMDashboardController controller) {
        this.dashboardController = controller;
    }

    @FXML
    private void createProject() {

        String name = projectNameField.getText().trim();
        String desc = projectDescriptionField.getText().trim();
        LocalDate deadline = projectDeadlineField.getValue();

        if (name.isEmpty() || desc.isEmpty() || deadline == null) {
            showAlert("Error", "Please fill all fields");
            return;
        }

        String id = UUID.randomUUID().toString();

        Project project = new Project(
                id,
                name,
                desc,
                deadline
        );


        saveProject(project);


        if (dashboardController != null) {
            dashboardController.refreshProjectsUI();
        }

        closeWindow();
    }


    private void saveProject(Project project) {
        try {
            Path path = Paths.get(PROJECTS_FILE);
            if (!Files.exists(path)) Files.createFile(path);

            String line = project.toFileString() + System.lineSeparator();
            Files.write(path, line.getBytes(), StandardOpenOption.APPEND);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void cancel() {
        closeWindow();
    }


    private void closeWindow() {
        Stage stage = (Stage) createBtn.getScene().getWindow();
        stage.close();
    }


    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
  }
}