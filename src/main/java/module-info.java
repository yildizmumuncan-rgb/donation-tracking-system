module com.donation {
    // JavaFX Modülleri
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // JSON Kütüphanesi
    requires com.google.gson;

    // Temel modüller
    requires java.base;
    requires javafx.swing;             // Grafikleri resme çevirmek için
    requires com.github.librepdf.openpdf; // PDF oluşturmak için
    requires java.desktop;
    // Uygulamayı başlatabilmek için
    exports com.donation.app;

    // Controller sınıflarını FXML okuyabilsin diye açıyoruz
    opens com.donation.controller to javafx.fxml;

    // --- HATAYI ÇÖZEN KISIM BURASI ---
    // Model sınıflarını (User, Donation) hem Gson (JSON için)
    // hem de javafx.base (TableView için) okuyabilsin diye açıyoruz.
    opens com.donation.model to com.google.gson, javafx.base;
}