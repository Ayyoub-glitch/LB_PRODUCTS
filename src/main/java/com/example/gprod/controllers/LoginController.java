package com.example.gprod.controllers;

import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;



import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML public ChoiceBox acc_selector;
    @FXML public Label payee_address_lbl;
    @FXML public TextField payee_address_fid;
    @FXML public TextField password_fid;
    @FXML public Button login_btn;
    @FXML public Label error_lbl;
    @FXML
    public void initialize() {
        acc_selector.setItems(javafx.collections.FXCollections.observableArrayList("Client", "Admin"));
    }
    @FXML
    private void handleLogin() {
        String address  = payee_address_fid.getText().trim();
        String password = password_fid.getText().trim();
        Object accountType = acc_selector.getValue();

        if (address.isEmpty() || password.isEmpty() || accountType == null) {
            error_lbl.setText("Veuillez remplir tous les champs !");
            return;
        }

        try {
            String fxmlPath = accountType.toString().equals("Admin")
                    ? "/Fxml/Admin/Admin.fxml"
                    : "/Fxml/Client/Client.fxml";

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) login_btn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(accountType.toString().equals("Admin") ? "Espace Admin - LB Products" : "Espace Client - LB Products");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            error_lbl.setText("Erreur lors du chargement !");
        }
    }
}