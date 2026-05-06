package com.donation.controller;

import com.donation.app.Main;
import com.donation.model.Donation;
import com.donation.model.Institution;
import com.donation.model.User;
import com.donation.util.DataStore;
import com.donation.util.UserSession;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class UserMainController {

    @FXML private Label userNameLabel;
    @FXML private ComboBox<Institution> institutionComboBox;
    @FXML private Label descriptionLabel;
    @FXML private ComboBox<String> paymentMethodComboBox;
    @FXML private TextField amountField;

    @FXML
    public void initialize() {
        // 1. Oturum açmış kullanıcıyı yükle
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser != null) {
            userNameLabel.setText(currentUser.getName() + " " + currentUser.getSurname());
        }

        // 2. Kurumları yükle
        List<Institution> institutions = DataStore.getInstance().getInstitutions();
        institutionComboBox.setItems(FXCollections.observableArrayList(institutions));

        // İlk kurumu seçili yap
        if (!institutions.isEmpty()) {
            institutionComboBox.getSelectionModel().selectFirst();
            handleInstitutionSelection();
        }

        // 3. Ödeme yöntemlerini yükle
        paymentMethodComboBox.setItems(FXCollections.observableArrayList(
                "Kredi Kartı", "Banka Kartı", "Havale", "EFT"
        ));
        paymentMethodComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleInstitutionSelection() {
        Institution selected = institutionComboBox.getSelectionModel().getSelectedItem();
        if (selected != null) {
            descriptionLabel.setText(selected.getDescription());
        }
    }

    @FXML
    private void handleDonate() {
        // Verileri al
        Institution institution = institutionComboBox.getSelectionModel().getSelectedItem();
        String paymentMethod = paymentMethodComboBox.getSelectionModel().getSelectedItem();
        String amountText = amountField.getText();
        User user = UserSession.getInstance().getCurrentUser();

        // Validasyon
        if (amountText.isEmpty()) {
            showAlert("Hata", "Lütfen bağış tutarını giriniz.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert("Hata", "Lütfen geçerli bir tutar giriniz.");
            return;
        }

        // Bağış nesnesini oluştur (Tarih formatı: YYYY-MM-DD)
        Donation donation = new Donation(
                user.getName() + " " + user.getSurname(),
                user.getPhone(),
                user.getEmail(),
                institution.getName(),
                amount,
                paymentMethod,
                LocalDate.now().toString()
        );

        // Kaydet
        DataStore.getInstance().addDonation(donation);

        // Başarılı mesajı
        showAlert("Teşekkürler", "Bağışınız başarıyla alındı! \nKurum: " + institution.getName() + "\nTutar: " + amount + " TL");

        // Alanı temizle
        amountField.clear();
    }

    @FXML
    private void handleLogout() throws IOException {
        UserSession.getInstance().clearSession();
        Main.setRoot("WelcomeView");
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}