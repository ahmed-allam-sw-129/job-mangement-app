package com.example.project_pl2.controllers;

import com.example.project_pl2.models.employee_model;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;
public class delete_controller extends adding_controller {
    @FXML
    private Button delete1,delete11;
    @FXML
    private TextField email,password;
    private Pane actualLabelContainer ;
    public void setSharedContainer(Pane container) {
        this.actualLabelContainer = container;
    }
    public void setDelete(ActionEvent e){
        String deleteEmail = email.getText().trim();
        String deletePassword = password.getText().trim();
        boolean itemDeleted = false;
        if (actualLabelContainer == null) {
            System.out.println("error5");
            return;
        }
        if(deleteEmail.isEmpty()||deletePassword.isEmpty()){
            System.out.println("error6");
        }
        else{


            int size = actualLabelContainer.getChildren().size();
            for (int i = size - 1; i >= 1; i--) {
                if (actualLabelContainer.getChildren().get(i) instanceof Label) {
                    Label label = (Label) actualLabelContainer.getChildren().get(i);
                    String labelText = label.getText();

                    if (labelText.contains(deletePassword) && labelText.contains(deleteEmail)) {

                        try {
                            if (deleteEmployeeData(deleteEmail,deletePassword)) {
                                actualLabelContainer.getChildren().remove(i);
                                itemDeleted = true;
                                System.out.println("delete completed" + labelText);
                            }
                        } catch (IOException ex) {
                            System.out.println("error deleting from file: " + ex.getMessage());
                        }
                        break;
                    }
                }
            }
            email.clear();
            password.clear();
            if (!itemDeleted) {
                System.out.println("error7");
            }
        }
    }
    @Override
    public void switcherdeleting(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/adding_gui.fxml"));
        Parent root = loader.load();
        adding_controller newController = loader.getController();
        if (this.actualLabelContainer != null) {
            newController.restoreState(this.actualLabelContainer);
        }
        Scene scene;
        Stage stagedel = (Stage) ((Node) e.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stagedel.setScene(scene);
        stagedel.show();
    }
}