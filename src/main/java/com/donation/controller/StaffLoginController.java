package com.donation.controller;

import com.donation.app.Main;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class StaffLoginController {

    @FXML private TextField codeField;
    @FXML private PasswordField passwordField;

    // Basitlik adına sabit bir personel tanımlıyoruz
    private static final String VALID_CODE = "admin";
    private static final String VALID_PASS = "12345";

    @FXML
    private void handleLogin() {
        String code = codeField.getText();
        String pass = passwordField.getText();

        if (code.equals(VALID_CODE) && pass.equals(VALID_PASS)) {
            // Başarılı giriş -> Personel Paneline git
            try {
                Main.setRoot("StaffMainView");
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert("Yetkisiz Giriş", "Personel kodu veya şifre hatalı!");
        }
    }

    @FXML
    private void handleBack() throws IOException {
        Main.setRoot("WelcomeView");
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}