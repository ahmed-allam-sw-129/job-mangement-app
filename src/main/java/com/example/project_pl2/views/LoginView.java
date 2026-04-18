package com.example.project_pl2.views;


import com.example.project_pl2.controllers.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class LoginView {

    private final VBox layout;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Button loginButton;

    public LoginView(Stage primaryStage) {

        usernameField = new TextField();
        passwordField = new PasswordField();
        loginButton = new Button("Login");


        String fieldStyle = "-fx-padding: 10px; -fx-border-color: #cccccc; -fx-border-radius: 5px; " +
                "-fx-background-radius: 5px; -fx-font-size: 14px; -fx-pref-height: 40px; -fx-pref-width: 300px;";

        usernameField.setPromptText("Enter your username");
        usernameField.setStyle(fieldStyle);

        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(fieldStyle);


        String buttonStyle = "-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-size: 16px; " +
                "-fx-font-weight: bold; -fx-padding: 10px 20px; -fx-background-radius: 5px; -fx-cursor: hand; -fx-pref-width: 300px;";

        loginButton.setStyle(buttonStyle);


        ImageView iconView = createIcon();
        iconView.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0.0, 0, 5);");


        Text welcomeText = new Text("Welcome Back!");
        welcomeText.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-fill: #333333;");

        Text subText = new Text("Sign in to continue");
        subText.setStyle("-fx-font-size: 14px; -fx-fill: #666666;");


        String labelStyle = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333333;";
        Label usernameLabel = new Label("Username:");
        usernameLabel.setStyle(labelStyle);
        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle(labelStyle);



        GridPane formGrid = new GridPane();
        formGrid.setVgap(15);
        formGrid.setHgap(10);
        formGrid.setPadding(new Insets(20, 40, 20, 40));
        formGrid.setAlignment(Pos.CENTER);

        formGrid.add(usernameLabel, 0, 0);
        formGrid.add(usernameField, 0, 1);
        formGrid.add(passwordLabel, 0, 2);
        formGrid.add(passwordField, 0, 3);

        VBox buttonBox = new VBox(10, loginButton);
        buttonBox.setAlignment(Pos.CENTER);
        formGrid.add(buttonBox, 0, 4);


        layout = new VBox(20);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(50, 0, 0, 0));
        layout.getChildren().addAll(iconView, welcomeText, subText, formGrid);
        layout.setStyle("-fx-background-color: #f7f7f7;");


        new LoginController(this, primaryStage);
    }

    private ImageView createIcon() {
        try {
            Image iconImage = new Image(getClass().getResourceAsStream("/images/project-management_11826948.png"));
            ImageView imageView = new ImageView(iconImage);
            imageView.setFitHeight(100);
            imageView.setFitWidth(100);
            return imageView;
        } catch (Exception e) {
            System.err.println("Error loading image: project-management_11826948.png.");
            return new ImageView();
        }
    }


    public VBox getLayout() {
        return layout;
    }

    public TextField getUsernameField() {
        return usernameField;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public Button getLoginButton() {
        return loginButton;
    }
}