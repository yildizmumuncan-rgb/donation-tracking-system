package com.donation.controller;

import com.donation.model.User;
import com.donation.util.DataStore;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class StaffUsersController {

    @FXML private TextField searchField;
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, String> colName;
    @FXML private TableColumn<User, String> colSurname;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colPhone;

    // Arama ve filtreleme işlemleri için ana veri listesi
    private ObservableList<User> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // 1. Tablo Sütunlarını Modele Bağla
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSurname.setCellValueFactory(new PropertyValueFactory<>("surname"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        // 2. Verileri Yükle
        refreshTable();

        // 3. Arama/Filtreleme Mantığı
        FilteredList<User> filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(user -> {
                // Arama kutusu boşsa hepsini göster
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (user.getName().toLowerCase().contains(lowerCaseFilter)) return true;
                if (user.getSurname().toLowerCase().contains(lowerCaseFilter)) return true;
                if (user.getEmail().toLowerCase().contains(lowerCaseFilter)) return true;
                if (user.getPhone().contains(lowerCaseFilter)) return true;

                return false;
            });
        });

        // 4. Sıralanabilir liste yap (Filtrelenmiş listeyi sarmala)
        SortedList<User> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(userTable.comparatorProperty());

        userTable.setItems(sortedData);
    }

    /**
     * Verileri DataStore'dan çekip tabloyu günceller.
     */
    private void refreshTable() {
        masterData.clear();
        masterData.addAll(DataStore.getInstance().getUsers());
    }

    @FXML
    private void handleDelete() {
        User selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert("Uyarı", "Lütfen silinecek bir kullanıcı seçiniz.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Silme Onayı");
        alert.setHeaderText("Kullanıcı Silinecek");
        alert.setContentText(selectedUser.getName() + " adlı kullanıcıyı silmek istediğinize emin misiniz?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Listeden ve DataStore'dan sil (Basit silme simülasyonu)
            DataStore.getInstance().getUsers().remove(selectedUser);
            // Tabloyu güncelle
            refreshTable();
        }
    }

    @FXML
    private void handleAdd() {
        showUserEditDialog(null);
    }

    @FXML
    private void handleEdit() {
        User selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            showUserEditDialog(selectedUser);
        } else {
            showAlert("Uyarı", "Lütfen düzenlenecek bir kullanıcı seçiniz.");
        }
    }

    /**
     * Kullanıcı ekleme/düzenleme pencresini açar.
     */
    private void showUserEditDialog(User user) {
        try {
            // FXML dosyasını yükle
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/UserFormView.fxml"));
            Parent page = loader.load();

            // Yeni bir stage (pencere) oluştur
            Stage dialogStage = new Stage();
            dialogStage.setTitle(user == null ? "Yeni Kullanıcı Ekle" : "Kullanıcı Düzenle");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(userTable.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            // Controller'a eriş ve kullanıcıyı set et
            UserFormController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setUser(user);

            // Pencereyi göster ve kapanana kadar bekle
            dialogStage.showAndWait();

            // Eğer "Kaydet"e basıldıysa tabloyu yenile
            if (controller.isOkClicked()) {
                refreshTable();
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Hata", "Form penceresi açılamadı: " + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}