package com.donation.controller;

import com.donation.app.Main;
import com.donation.model.User;
import com.donation.util.DataStore;
import com.donation.util.SecurityUtil;
import com.donation.util.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

public class UserLoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Hata", "Lütfen tüm alanları doldurunuz.");
            return;
        }

        // Kullanıcıyı doğrula
        User foundUser = authenticate(email, password);

        if (foundUser != null) {
            // Oturumu başlat
            UserSession.getInstance().setCurrentUser(foundUser);

            // Kullanıcı Ana Ekranına yönlendir
            try {
                Main.setRoot("UserMainView");
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert("Giriş Başarısız", "E-posta veya şifre hatalı.");
        }
    }

    private User authenticate(String email, String password) {
        List<User> users = DataStore.getInstance().getUsers();
        String inputHash = SecurityUtil.hashPassword(password);

        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email) && user.getPasswordHash().equals(inputHash)) {
                return user;
            }
        }
        return null;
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