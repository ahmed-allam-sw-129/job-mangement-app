package com.example.project_pl2.controllers;

import com.example.project_pl2.models.employee_model;
import com.example.project_pl2.utils.Session;
import com.example.project_pl2.views.LoginView;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class adding_controller extends employee_model {
    @FXML
    protected TextField field1, field2, field3, field4;
    @FXML
    protected RadioButton manger, member, admin;
    @FXML
    protected Button submit,delete,over,logout;
    @FXML
    protected  Pane labelContainer;
    private double distance = 30;
    protected String name;
    protected String password;
    protected String email;
    protected String username;
    protected String work ;
    public void loadAndDisplayEmployees() {
        if (labelContainer == null) {
            System.err.println("error1");
            return;
        }
        while (labelContainer.getChildren().size() > 1) {
            labelContainer.getChildren().remove(1);
        }

        try {
            List<String> employeeRecords = getAllEmployeesData();
            for (String record : employeeRecords) {
                String[] parts = record.split(", ");
                if (parts.length >= 5) {
                    String info = String.format("  | %s | %s | %s | %s | %s",
                            parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim(), parts[4].trim());

                    Label newLabel = new Label(info);
                    newLabel.setTextFill(Color.WHITE);
                    newLabel.setLayoutY(distance);
                    newLabel.setLayoutX(30);
                    labelContainer.getChildren().add(newLabel);
                    distance  += 20;
                }
            }
            this.distance = distance;
        } catch (IOException e) {
            System.err.println("error2" + e.getMessage());
        }
    }

    public void setWork(ActionEvent e) {
        if (admin.isSelected()) {
            work = admin.getText();
        } else if (manger.isSelected()) {
            work = manger.getText();
        } else if (member.isSelected()) {
            work = member.getText();
        }
    }
    @FXML
    public void getinfo(ActionEvent e) {
        name = field1.getText();
        password = field2.getText();
        email = field3.getText();
        username = field4.getText();
    }
    @FXML
    public void ShowInfoInTable(ActionEvent e) {
        getinfo(e);
        setWork(e);
        if (!name.isEmpty() && !password.isEmpty() && !email.isEmpty() && !username.isEmpty() && work != null) {

            try {
                saveemployee(name,password,email,username,work);
            } catch (Exception ex) {
                System.out.println("error3 " + ex.getMessage());
            }

            String info = String.format("  | %s | %s | %s | %s | %s",
                    name, password, email, username, work);
            loadAndDisplayEmployees();
            field1.clear();
            field2.clear();
            field3.clear();
            field4.clear();
            admin.setSelected(false);
            manger.setSelected(false);
            member.setSelected(false);
        } else {
            System.out.println("error4");
        }
    }
    public void setSharedContainer(Pane container) {
        this.labelContainer = container;
    }
@FXML
    public void switcherdeleting( ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/delete_gui.fxml"));
        Parent root = loader.load();
        delete_controller deleteController = loader.getController();
        deleteController.setSharedContainer(labelContainer);
        Scene scene;
        Stage stagedel = (Stage) ((Node) e.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stagedel.setScene(scene);
        stagedel.show();
    }
    @FXML
    public void switcherover(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dashboard.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }
    @FXML
    public void switchlogout(){}
    @FXML
    public void switcheradding( ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/updting_gui.fxml"));
        Parent root = loader.load();
        Scene scene;
        updating_controller updatingController = loader.getController();
        updatingController.setSharedContainer(labelContainer);
        Stage stagedel = (Stage) ((Node) e.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stagedel.setScene(scene);
        stagedel.show();
    }
    public void restoreState(Pane restoredPane) {
        loadAndDisplayEmployees();
        if (restoredPane != null && !restoredPane.getChildren().isEmpty()) {
            labelContainer.getChildren().clear();
            labelContainer.getChildren().addAll(restoredPane.getChildren());
            double max_y = 30;
            if (labelContainer.getChildren().size() > 1) {
                Label lastLabel = (Label) labelContainer.getChildren().get(labelContainer.getChildren().size() - 1);
                max_y = lastLabel.getLayoutY() + 20;
            }this.distance = max_y;}
    }
}