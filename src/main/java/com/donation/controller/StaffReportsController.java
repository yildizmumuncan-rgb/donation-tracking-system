package com.donation.controller;

import com.donation.model.Donation;
import com.donation.util.DataStore;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import javafx.collections.FXCollections;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.SnapshotParameters;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.Chart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class StaffReportsController {

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ComboBox<String> chartTypeComboBox;

    @FXML private BarChart<String, Number> barChart;
    @FXML private LineChart<String, Number> lineChart;
    @FXML private Label placeholderLabel;

    @FXML
    public void initialize() {
        // Grafik türlerini yükle
        chartTypeComboBox.setItems(FXCollections.observableArrayList(
                "Kurum Bazlı Dağılım (Çubuk)",
                "Zaman Bazlı Dağılım (Çizgi)"
        ));
        chartTypeComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleGenerateReport() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        if (start == null || end == null) {
            showAlert("Uyarı", "Lütfen başlangıç ve bitiş tarihlerini seçiniz.");
            return;
        }

        if (start.isAfter(end)) {
            showAlert("Hata", "Başlangıç tarihi bitiş tarihinden sonra olamaz.");
            return;
        }

        // Grafik türünü al
        String chartType = chartTypeComboBox.getSelectionModel().getSelectedItem();
        List<Donation> allDonations = DataStore.getInstance().getDonations();

        // Verileri temizle ve hazırla
        placeholderLabel.setVisible(false);
        barChart.getData().clear();
        lineChart.getData().clear();

        if (chartType.contains("Çubuk")) {
            setupBarChart(allDonations, start, end);
        } else {
            setupLineChart(allDonations, start, end);
        }
    }

    private void setupBarChart(List<Donation> donations, LocalDate start, LocalDate end) {
        // Görünürlük ayarla
        barChart.setVisible(true);
        lineChart.setVisible(false);

        // Veri Gruplama: Hangi kuruma ne kadar bağış yapılmış?
        Map<String, Double> institutionTotals = new HashMap<>();

        for (Donation d : donations) {
            try {
                LocalDate dDate = LocalDate.parse(d.getDate());
                if (!dDate.isBefore(start) && !dDate.isAfter(end)) {
                    institutionTotals.put(d.getInstitutionName(),
                            institutionTotals.getOrDefault(d.getInstitutionName(), 0.0) + d.getAmount());
                }
            } catch (Exception e) {
                // Tarih parse hatası varsa atla
            }
        }

        // Grafiğe Ekle
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Toplam Bağış Miktarı");

        for (Map.Entry<String, Double> entry : institutionTotals.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        barChart.getData().add(series);
    }

    private void setupLineChart(List<Donation> donations, LocalDate start, LocalDate end) {
        // Görünürlük ayarla
        lineChart.setVisible(true);
        barChart.setVisible(false);

        // Veri Gruplama: Tarihe göre toplamlar (TreeMap ile tarih sıralı olur)
        Map<String, Double> dateTotals = new TreeMap<>();

        for (Donation d : donations) {
            try {
                LocalDate dDate = LocalDate.parse(d.getDate());
                if (!dDate.isBefore(start) && !dDate.isAfter(end)) {
                    dateTotals.put(d.getDate(),
                            dateTotals.getOrDefault(d.getDate(), 0.0) + d.getAmount());
                }
            } catch (Exception e) {
                // Tarih parse hatası varsa atla
            }
        }

        // Grafiğe Ekle
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Günlük Bağış Hacmi");

        for (Map.Entry<String, Double> entry : dateTotals.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        lineChart.getData().add(series);
    }

    @FXML
    private void handlePdfExport() {
        // Hangi grafik aktifse onu al
        Chart activeChart = null;
        if (barChart.isVisible()) activeChart = barChart;
        else if (lineChart.isVisible()) activeChart = lineChart;

        if (activeChart == null) {
            showAlert("Uyarı", "Lütfen önce bir rapor oluşturun.");
            return;
        }

        // Kayıt Yeri Seç
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Grafik Raporunu Kaydet");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Dosyası", "*.pdf"));
        fileChooser.setInitialFileName("Grafik_Raporu_" + LocalDate.now() + ".pdf");
        File file = fileChooser.showSaveDialog(startDatePicker.getScene().getWindow());

        if (file != null) {
            try {
                createChartPdf(file, activeChart);
                showAlert("Başarılı", "Grafik PDF olarak kaydedildi.");
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Hata", "PDF oluşturulamadı: " + e.getMessage());
            }
        }
    }

    private void createChartPdf(File file, Chart chart) throws IOException, DocumentException {
        // 1. Grafiğin anlık görüntüsünü (Snapshot) al
        WritableImage image = chart.snapshot(new SnapshotParameters(), null);

        // 2. JavaFX Resmini -> Byte Dizisine çevir (PNG formatında)
        ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
        ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", byteOutput);

        // 3. PDF Dokümanını oluştur
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // Başlık
        document.add(new Paragraph("Finansal Grafik Raporu\n\n",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, "Cp1254", 18)));

        // 4. Resmi PDF'e ekle
        Image pdfImage = Image.getInstance(byteOutput.toByteArray());

        // Resmi sayfaya sığdır
        pdfImage.scaleToFit(500, 500);
        pdfImage.setAlignment(Image.ALIGN_CENTER);

        document.add(pdfImage);

        // Alt bilgi
        document.add(new Paragraph("\nOluşturulma Tarihi: " + LocalDate.now()));

        document.close();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}