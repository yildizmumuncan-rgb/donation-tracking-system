package com.donation.controller;

import com.donation.model.Donation;
import com.donation.util.DataStore;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;

public class StaffTransactionsController {

    @FXML private TextField searchField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;

    @FXML private TableView<Donation> donationTable;
    @FXML private TableColumn<Donation, String> colName;
    @FXML private TableColumn<Donation, String> colPhone;
    @FXML private TableColumn<Donation, String> colEmail;
    @FXML private TableColumn<Donation, String> colInstitution;
    @FXML private TableColumn<Donation, Double> colAmount;
    @FXML private TableColumn<Donation, String> colMethod;
    @FXML private TableColumn<Donation, String> colDate;

    @FXML private Label totalAmountLabel;

    private ObservableList<Donation> masterData = FXCollections.observableArrayList();
    private FilteredList<Donation> filteredData;

    @FXML
    public void initialize() {
        // 1. Sütunları Modele Bağla
        colName.setCellValueFactory(new PropertyValueFactory<>("userName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("userPhone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("userEmail"));
        colInstitution.setCellValueFactory(new PropertyValueFactory<>("institutionName"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        // 2. Verileri Yükle
        masterData.addAll(DataStore.getInstance().getDonations());

        // 3. Filtrelenmiş Liste Oluştur
        filteredData = new FilteredList<>(masterData, p -> true);

        // 4. Arama Kutusu Dinleyicisi
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateFilter();
        });

        // 5. Sıralama ve Tabloya Bağlama
        SortedList<Donation> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(donationTable.comparatorProperty());
        donationTable.setItems(sortedData);

        // Toplam tutarı hesapla
        calculateTotal();
    }

    @FXML
    private void handleDateFilter() {
        updateFilter();
    }

    @FXML
    private void handleClearFilter() {
        searchField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        updateFilter();
    }

    private void updateFilter() {
        filteredData.setPredicate(donation -> {
            // 1. Metin Araması Kontrolü
            String searchText = searchField.getText();
            boolean matchText = true;

            if (searchText != null && !searchText.isEmpty()) {
                String lower = searchText.toLowerCase();
                matchText = donation.getUserName().toLowerCase().contains(lower) ||
                        donation.getUserPhone().contains(lower) ||
                        donation.getUserEmail().toLowerCase().contains(lower) ||
                        donation.getInstitutionName().toLowerCase().contains(lower);
            }

            // 2. Tarih Aralığı Kontrolü
            boolean matchDate = true;
            try {
                LocalDate donationDate = LocalDate.parse(donation.getDate());
                if (startDatePicker.getValue() != null) {
                    matchDate = matchDate && !donationDate.isBefore(startDatePicker.getValue());
                }
                if (endDatePicker.getValue() != null) {
                    matchDate = matchDate && !donationDate.isAfter(endDatePicker.getValue());
                }
            } catch (Exception e) {
                // Tarih parse hatası olursa o kaydı gösterme
                matchDate = false;
            }

            return matchText && matchDate;
        });

        calculateTotal();
    }

    private void calculateTotal() {
        double total = 0;
        for (Donation d : filteredData) {
            total += d.getAmount();
        }
        totalAmountLabel.setText("Toplam Tutar: " + String.format("%.2f", total) + " TL");
    }

    @FXML
    private void handlePdfExport() {
        if (filteredData.isEmpty()) {
            showAlert("Uyarı", "Dışa aktarılacak veri bulunamadı.");
            return;
        }

        // Kullanıcıya kaydetme penceresi aç
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("PDF Olarak Kaydet");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Dosyası", "*.pdf"));
        fileChooser.setInitialFileName("Bagis_Listesi_" + LocalDate.now() + ".pdf");
        File file = fileChooser.showSaveDialog(donationTable.getScene().getWindow());

        if (file != null) {
            try {
                createTransactionPdf(file);
                showAlert("Başarılı", "PDF dosyası başarıyla oluşturuldu:\n" + file.getAbsolutePath());
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Hata", "PDF oluşturulurken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    private void createTransactionPdf(File file) throws IOException, DocumentException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // Türkçe Karakter Desteği İçin "Cp1254" kodlaması
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, "Cp1254", 18);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, "Cp1254", 12);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, "Cp1254", 10);

        // Başlık
        Paragraph title = new Paragraph("Bağış İşlemleri Raporu\n\n", titleFont);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);

        // Tablo Oluştur (7 Sütun)
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);

        // Tablo Başlıkları
        String[] headers = {"Ad Soyad", "Telefon", "E-posta", "Kurum", "Tutar", "Yöntem", "Tarih"};
        for (String header : headers) {
            table.addCell(new Paragraph(header, headerFont));
        }

        // Verileri Ekle
        for (Donation d : filteredData) {
            table.addCell(new Paragraph(d.getUserName(), normalFont));
            table.addCell(new Paragraph(d.getUserPhone(), normalFont));
            table.addCell(new Paragraph(d.getUserEmail(), normalFont));
            table.addCell(new Paragraph(d.getInstitutionName(), normalFont));
            table.addCell(new Paragraph(d.getAmount() + " TL", normalFont));
            table.addCell(new Paragraph(d.getPaymentMethod(), normalFont));
            table.addCell(new Paragraph(d.getDate(), normalFont));
        }

        document.add(table);

        // Toplam Tutar
        Paragraph total = new Paragraph("\n" + totalAmountLabel.getText(), headerFont);
        total.setAlignment(Paragraph.ALIGN_RIGHT);
        document.add(total);

        document.close();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}