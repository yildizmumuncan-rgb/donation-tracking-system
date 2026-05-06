package com.donation.controller;

import com.donation.model.User;
import com.donation.util.DataStore;
import com.donation.util.SecurityUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class UserFormController {

    @FXML private Label titleLabel;
    @FXML private TextField nameField;
    @FXML private TextField surnameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;

    private Stage dialogStage;
    private User user;
    private boolean okClicked = false;
    private boolean isEditMode = false;

    /**
     * Dialog penceresini set eder.
     */
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    /**
     * Düzenlenecek kullanıcıyı forma yükler.
     */
    public void setUser(User user) {
        this.user = user;
        this.isEditMode = (user != null);

        if (isEditMode) {
            titleLabel.setText("Kullanıcı Düzenle");
            nameField.setText(user.getName());
            surnameField.setText(user.getSurname());
            emailField.setText(user.getEmail());
            phoneField.setText(user.getPhone());
            passwordField.setPromptText("Değiştirmek için yeni şifre girin");
        } else {
            titleLabel.setText("Yeni Kullanıcı Ekle");
            this.user = new User(); // Boş bir user oluştur
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            // Nesneyi güncelle
            user.setName(nameField.getText());
            user.setSurname(surnameField.getText());
            user.setEmail(emailField.getText());
            user.setPhone(phoneField.getText());

            // Şifre alanı doluysa veya yeni kullanıcıysa şifreyi işle
            if (!passwordField.getText().isEmpty()) {
                user.setPasswordHash(SecurityUtil.hashPassword(passwordField.getText()));
            } else if (!isEditMode) {
                // Yeni kullanıcı ama şifre girilmemişse (Validation'da yakalanmalı ama ekstra güvenlik)
                showAlert("Hata", "Yeni kullanıcı için şifre zorunludur.");
                return;
            }

            // DataStore işlemleri
            DataStore dataStore = DataStore.getInstance();
            if (isEditMode) {
                // Mevcut kullanıcıyı listeden silip güncel halini ekleyerek dosyayı yeniliyoruz
                // (Pratik güncelleme yöntemi)
                // Not: Gerçek hayatta ID bazlı update yapılır.
                // Burada referans aynı olduğu için listedeki nesne güncellendi,
                // ancak dosyaya yazmak için remove/add tetiklemesi yapıyoruz.
                dataStore.getUsers().remove(user);
                dataStore.addUser(user);
            } else {
                dataStore.addUser(user);
            }

            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (nameField.getText() == null || nameField.getText().isEmpty()) errorMessage += "Geçersiz ad!\n";
        if (surnameField.getText() == null || surnameField.getText().isEmpty()) errorMessage += "Geçersiz soyad!\n";
        if (emailField.getText() == null || emailField.getText().isEmpty()) errorMessage += "Geçersiz e-posta!\n";
        if (phoneField.getText() == null || phoneField.getText().isEmpty()) errorMessage += "Geçersiz telefon!\n";

        if (!isEditMode && (passwordField.getText() == null || passwordField.getText().isEmpty())) {
            errorMessage += "Şifre alanı boş olamaz!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            showAlert("Geçersiz Alanlar", errorMessage);
            return false;
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}