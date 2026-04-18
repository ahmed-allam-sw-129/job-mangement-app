package com.example.project_pl2.controllers;

import com.example.project_pl2.models.employee_model;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import java.io.IOException;
public class updating_controller extends adding_controller {
    @FXML
    private Button submit, update;
    @FXML
    private TextField cemail,cpassword,newname,newemail,newusername,newpassword;
    private Pane actualLabelContainer;
    public void setSharedContainer(Pane container) {
        this.actualLabelContainer = container;
    }
    @FXML
    public void updateUserLabel(ActionEvent event) {
        String searchEmail = cemail.getText();
        String searchPassword = cpassword.getText();
        String nameValue = newname.getText();
        String emailValue = newemail.getText();
        String usernameValue = newusername.getText();
        String passwordValue = newpassword.getText();

        if (searchEmail.isEmpty() || searchPassword.isEmpty()) {
            System.out.println("error");
            return;
        }

        boolean found = false;

        if (actualLabelContainer == null) {
            System.out.println("error");
            return;
        }



        for (Node node : actualLabelContainer.getChildren()) {
            if (node instanceof Label) {
                Label label = (Label) node;
                String labelText = label.getText();
                String[] parts = labelText.split("\\|");
                if (parts.length >= 6) {
                    String currentEmailInLabel = parts[3].trim();
                    String currentPasswordInLabel = parts[2].trim();

                    if (currentEmailInLabel.equals(searchEmail) && currentPasswordInLabel.equals(searchPassword)) {

                        boolean fileUpdated = false;

                        try {
                            fileUpdated = updateEmployeeData(searchEmail,searchPassword,nameValue,emailValue,usernameValue ,passwordValue);
                        } catch (IOException e) {
                            System.out.println("error8 " + e.getMessage());
                        }

                        if (fileUpdated) {

                            if (!nameValue.isEmpty()) {
                                parts[1] = " " + nameValue + " ";
                            }

                            if (!passwordValue.isEmpty()) {
                                parts[2] = " " + passwordValue + " ";
                            }

                            if (!emailValue.isEmpty()) {
                                parts[3] = " " + emailValue + " ";
                            }

                            if (!usernameValue.isEmpty()) {
                                parts[4] = " " + usernameValue + " ";
                            }

                            StringBuilder newText = new StringBuilder();
                            for (int i = 0; i < parts.length; i++) {
                                newText.append(parts[i]);
                                if (i < parts.length - 1) {
                                    newText.append("|");
                                }
                            }

                            label.setText(newText.toString());
                            found = true;
                            System.out.println("ahmedaraby");
                            break;
                        }
                    }
                }
            }
        }
        if (!found) {
            System.out.println("not found");
        }
        cemail.clear();
        cpassword.clear();
        newname.clear();
        newemail.clear();
        newusername.clear();
        newpassword.clear();
    } @Override
    public void switcheradding( ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/adding_gui.fxml"));
        Parent root = loader.load();
        adding_controller addingController = loader.getController();
        if (this.actualLabelContainer != null) {
            addingController.restoreState(this.actualLabelContainer);
        }
        Scene scene;
        Stage stagedel = (Stage) ((Node) e.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stagedel.setScene(scene);
        stagedel.show();
    }
}