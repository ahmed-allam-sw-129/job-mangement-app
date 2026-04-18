package com.example.project_pl2.controllers;



import com.example.project_pl2.models.User;
import com.example.project_pl2.models.UserDAO;
import com.example.project_pl2.utils.Session;
import com.example.project_pl2.views.LoginView;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.io.IOException;

public class LoginController {

    private final LoginView view;
    private final UserDAO userDAO;
    private final Stage primaryStage;

    public LoginController(LoginView view, Stage primaryStage) {
        this.view = view;
        this.userDAO = new UserDAO();
        this.primaryStage = primaryStage;
        setupEventHandlers();
    }


    private void setupEventHandlers() {
        view.getLoginButton().setOnAction(e -> {
            try {
                handleLogin();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
    }


    private void handleLogin() throws IOException {
        String username = view.getUsernameField().getText();
        String password = view.getPasswordField().getText();


        User foundUser = userDAO.getUserByUsername(username);

        if (foundUser != null) {

            if (foundUser.getPasswordHash().equals(password)) {
                showSuccessAlert("Login Successful", "Welcome, " + username + "! Role: " + foundUser.getRole());
                 Session.setUser(foundUser);
                navigateToDashboard(foundUser);


            } else {
                showErrorAlert("Login Failed", "Invalid username or password.");
            }
        } else {
            showErrorAlert("Login Failed", "Invalid username or password.");
        }
    }

    private void navigateToDashboard(User user) throws IOException {
        Session.setUser(user);
        String role = user.getRole();
        Scene newScene = null;
        String title = null;

        switch (role) {

            case "Administrator":{
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/views/adding_gui.fxml")
                );
                Scene scene = new Scene(loader.load(), 650, 450);
                newScene = scene;
                title = "Admin Dashboard";
            }
            break;
            case "ProjectManager":
                try {
                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/views/PMDashboard.fxml")
                    );

                    Scene scene = new Scene(loader.load(), 1100, 850);

                    primaryStage.setTitle("Project Manager Dashboard");
                    primaryStage.setScene(scene);
                    primaryStage.centerOnScreen();

                } catch (IOException e) {
                    e.printStackTrace();
                    showErrorAlert("Error", "Failed to load PM Dashboard.");
                }
                return;
            case "TeamMember":
                try {
                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/views/TeamDashboard.fxml")
                    );

                    Scene scene = new Scene(loader.load(), 1000, 850);

                    primaryStage.setTitle("Team Dashboard");
                    primaryStage.setScene(scene);
                    primaryStage.centerOnScreen();

                } catch (IOException e) {
                    e.printStackTrace();
                    showErrorAlert("Error", "Failed to load Team Dashboard.");
                }
                return;
            case "overview":{

            } try {
                FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/dashboard.fxml")
                );


                Scene scene = new Scene(loader.load(), 1000, 450);

                primaryStage.setTitle("Team Dashboard");
                primaryStage.setScene(scene);
                primaryStage.centerOnScreen();

            } catch (IOException e) {
                e.printStackTrace();
                showErrorAlert("Error", "Failed to load Team Dashboard.");
            }
            return;
            default:
                System.err.println("Unrecognized role: " + role);
                return;
        }
        if (newScene != null) {
            primaryStage.setTitle(title);
            primaryStage.setScene(newScene);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
        }
    }
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

