package com.donation.controller;

import com.donation.app.Main;
import com.donation.model.User;
import com.donation.util.DataStore;
import com.donation.util.SecurityUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.regex.Pattern;

public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField surnameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    // Şifre kuralı: En az 8 karakter, 1 büyük, 1 küçük, 1 rakam, 1 özel karakter
    private static final String PASSWORD_PATTERN =
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!._-])(?=\\S+$).{8,}$";

    @FXML
    private void handleRegister() {
        String name = nameField.getText();
        String surname = surnameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // 1. Boş alan kontrolü
        if (name.isEmpty() || surname.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Hata", "Lütfen tüm alanları doldurunuz.");
            return;
        }

        // 2. Şifre eşleşme kontrolü
        if (!password.equals(confirmPassword)) {
            showAlert("Hata", "Şifreler eşleşmiyor!");
            return;
        }

        // 3. Şifre karmaşıklık kontrolü
        if (!Pattern.matches(PASSWORD_PATTERN, password)) {
            showAlert("Güvensiz Şifre",
                    "Şifreniz en az 8 karakter olmalı;\n" +
                            "En az 1 büyük harf,\n" +
                            "En az 1 küçük harf,\n" +
                            "En az 1 rakam ve\n" +
                            "En az 1 özel karakter içermelidir.");
            return;
        }

        // 4. Kayıt İşlemi
        // Şifreyi hashle
        String passwordHash = SecurityUtil.hashPassword(password);

        // Yeni kullanıcı oluştur
        User newUser = new User(name, surname, email, phone, passwordHash);

        // Veri tabanına (JSON) ekle
        DataStore.getInstance().addUser(newUser);

        showAlert("Başarılı", "Kayıt başarıyla oluşturuldu! Giriş ekranına yönlendiriliyorsunuz.");

        // Giriş ekranına yönlendir
        try {
            Main.setRoot("UserLoginView");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() throws IOException {
        Main.setRoot("WelcomeView");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}