
package com.example.project_pl2.app;
import com.example.project_pl2.views.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class MainApplication extends Application {

    private static final String APP_TITLE = "Project Management System - Login";

    @Override
    public void start(Stage primaryStage) {


        LoginView loginView = new LoginView(primaryStage);

        Scene scene = new Scene(loginView.getLayout(), 400, 550);

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
